package me.owdding.chroma.internals

import com.mojang.blaze3d.buffers.Std140Builder
import com.mojang.blaze3d.buffers.Std140SizeCalculator
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.renderpearl.api.buffers.GpuBuffer
import org.lwjgl.system.MemoryStack

internal object MeowddingSystemTimeUniform : AutoCloseable {
    private val SIZE = Std140SizeCalculator().putInt().get()
    val buffer: GpuBuffer =
        RenderSystem.getDevice().createBuffer({ "Meowdding System Time" }, GpuBuffer.USAGE_COPY_DST or GpuBuffer.USAGE_UNIFORM, SIZE.toLong())

    fun update() {
        MemoryStack.stackPush().use { stack ->
            val buffer = Std140Builder.onStack(stack, SIZE).putInt((System.currentTimeMillis() % 36e+5).toInt()).get()
            RenderSystem.getDevice().createCommandEncoder().writeToBuffer(this.buffer.slice(), buffer)
        }
    }

    override fun close() {
        buffer.close()
    }
}
