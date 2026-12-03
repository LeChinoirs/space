package com.spatialcontacts.ui.map.physics

import com.spatialcontacts.data.model.Contact
import com.spatialcontacts.data.model.Link
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

// Physics configuration
data class PhysicsConfig(
    val repulsionStrength: Float = 8000f,      // Coulomb repulsion
    val springStrength: Float = 0.08f,         // Link spring stiffness
    val springLength: Float = 180f,            // Ideal link length
    val damping: Float = 0.85f,                // Velocity damping per frame
    val maxVelocity: Float = 800f,             // Velocity clamp
    val minDistance: Float = 40f,              // Minimum node distance
    val centerGravity: Float = 0.005f,         // Weak pull to center
    val boundsPadding: Float = 200f,           // World bounds padding
)

data class NodeState(
    val id: java.util.UUID,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var fixed: Boolean = false,    // User is dragging this node
    var mass: Float = 1f
) {
    fun applyForce(fx: Float, fy: Float) {
        if (!fixed) {
            vx += fx / mass
            vy += fy / mass
        }
    }

    fun integrate(dt: Float = 1f) {
        if (!fixed) {
            x += vx * dt
            y += vy * dt
            // Damping
            vx *= damping
            vy *= damping
            // Clamp velocity
            val speed = sqrt(vx * vx + vy * vy)
            if (speed > maxVelocity) {
                vx = vx / speed * maxVelocity
                vy = vy / speed * maxVelocity
            }
        }
    }
}

class ForceSimulation(
    private val config: PhysicsConfig = PhysicsConfig()
) {
    private val nodes = mutableMapOf<java.util.UUID, NodeState>()
    private val links = mutableListOf<Link>()
    private var bounds = Bounds(-10000f, -10000f, 10000f, 10000f)
    private var running = false
    private var job: Job? = null
    private val updateChannel = Channel<SimulationSnapshot>(capacity = 1)
    
    val updates: ReceiveChannel<SimulationSnapshot> = updateChannel

    data class SimulationSnapshot(
        val positions: Map<java.util.UUID, Pair<Float, Float>>,
        val kineticEnergy: Float
    )

    fun setNodes(contacts: List<Contact>) {
        val newNodes = mutableMapOf<java.util.UUID, NodeState>()
        contacts.forEach { contact ->
            val existing = nodes[contact.id]
            newNodes[contact.id] = existing?.apply {
                x = contact.positionX.toFloat()
                y = contact.positionY.toFloat()
            } ?: NodeState(
                id = contact.id,
                x = contact.positionX.toFloat(),
                y = contact.positionY.toFloat()
            )
        }
        nodes.clear()
        nodes.putAll(newNodes)
        updateBounds()
    }

    fun setLinks(links: List<Link>) {
        this.links.clear()
        this.links.addAll(links)
    }

    fun start(scope: CoroutineScope) {
        if (running) return
        running = true
        job = scope.launch {
            var lastTime = System.nanoTime()
            while (running) {
                val now = System.nanoTime()
                val dt = min((now - lastTime) / 1_000_000_000f, 0.05f) // Max 50ms steps
                lastTime = now
                step(dt)
                sendSnapshot()
                kotlinx.coroutines.delay(16) // ~60fps
            }
        }
    }

    fun stop() {
        running = false
        job?.cancel()
        job = null
    }

    fun setNodeFixed(id: java.util.UUID, fixed: Boolean) {
        nodes[id]?.let { it.fixed = fixed }
    }

    fun setNodePosition(id: java.util.UUID, x: Float, y: Float) {
        nodes[id]?.let {
            it.x = x
            it.y = y
            it.vx = 0f
            it.vy = 0f
        }
    }

    fun getNodePosition(id: java.util.UUID): Pair<Float, Float>? {
        return nodes[id]?.let { it.x to it.y }
    }

    fun getAllPositions(): Map<java.util.UUID, Pair<Float, Float>> {
        return nodes.mapValues { (k, v) -> v.x to v.y }
    }

    private fun step(dt: Float) {
        // 1. Repulsion between all nodes (Barnes-Hut would be better for >500 nodes)
        val nodeList = nodes.values.toList()
        for (i in 0 until nodeList.size) {
            val a = nodeList[i]
            if (a.fixed) continue
            for (j in i + 1 until nodeList.size) {
                val b = nodeList[j]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val distSq = dx * dx + dy * dy
                val dist = max(sqrt(distSq), config.minDistance)
                val force = config.repulsionStrength / (dist * dist)
                val fx = force * dx / dist
                val fy = force * dy / dist
                a.applyForce(-fx, -fy)
                b.applyForce(fx, fy)
            }
        }

        // 2. Spring forces from links
        for (link in links) {
            val a = nodes[link.sourceId]
            val b = nodes[link.targetId]
            if (a == null || b == null) continue
            
            val dx = b.x - a.x
            val dy = b.y - a.y
            val dist = max(sqrt(dx * dx + dy * dy), config.minDistance)
            val force = config.springStrength * (dist - config.springLength)
            val fx = force * dx / dist
            val fy = force * dy / dist
            
            if (!a.fixed) a.applyForce(fx, fy)
            if (!b.fixed) b.applyForce(-fx, -fy)
        }

        // 3. Center gravity (weak)
        val centerX = (bounds.minX + bounds.maxX) / 2
        val centerY = (bounds.minY + bounds.maxY) / 2
        for (node in nodes.values) {
            if (!node.fixed) {
                val dx = centerX - node.x
                val dy = centerY - node.y
                node.applyForce(dx * config.centerGravity, dy * config.centerGravity)
            }
        }

        // 4. Integrate
        var kineticEnergy = 0f
        for (node in nodes.values) {
            node.integrate(dt)
            kineticEnergy += node.vx * node.vx + node.vy * node.vy
            
            // Soft bounds
            if (node.x < bounds.minX) { node.x = bounds.minX; node.vx *= -0.3f }
            if (node.x > bounds.maxX) { node.x = bounds.maxX; node.vx *= -0.3f }
            if (node.y < bounds.minY) { node.y = bounds.minY; node.vy *= -0.3f }
            if (node.y > bounds.maxY) { node.y = bounds.maxY; node.vy *= -0.3f }
        }

        // 5. Update bounds based on node positions
        updateBounds()
    }

    private fun updateBounds() {
        if (nodes.isEmpty()) return
        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        
        for (node in nodes.values) {
            minX = min(minX, node.x)
            minY = min(minY, node.y)
            maxX = max(maxX, node.x)
            maxY = max(maxY, node.y)
        }
        
        val pad = config.boundsPadding
        bounds = Bounds(minX - pad, minY - pad, maxX + pad, maxY + pad)
    }

    private fun sendSnapshot() {
        val positions = nodes.mapValues { (k, v) -> v.x to v.y }
        val kineticEnergy = nodes.values.sumOf { it.vx * it.vx + it.vy * it.vy }
        updateChannel.trySend(SimulationSnapshot(positions, kineticEnergy))
    }

    fun isSettled(): Boolean {
        return nodes.values.none { it.fixed } && 
               nodes.values.sumOf { it.vx * it.vx + it.vy * it.vy } < 1f
    }
}

data class Bounds(
    val minX: Float,
    val minY: Float,
    val maxX: Float,
    val maxY: Float
)