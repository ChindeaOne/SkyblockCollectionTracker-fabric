package io.github.chindeaone.collectiontracker.utils.render.screen

import io.github.chindeaone.collectiontracker.utils.Colors
import io.github.chindeaone.collectiontracker.utils.ResourceUtils
import io.github.chindeaone.collectiontracker.utils.render.RenderUtils
import io.github.chindeaone.collectiontracker.utils.render.ScaleUtils
import io.github.chindeaone.collectiontracker.utils.render.scissor
import io.github.chindeaone.collectiontracker.utils.render.screen.core.BaseScrollableScreen
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component

class FaqScreen(oldScreen: AbstractContainerScreen<*>?) : BaseScrollableScreen(oldScreen) {

    override val screenTitle
        get() = Component.literal("FAQ").withColor(Colors.WHITE.color)

    private val faqLines: List<String> by lazy {
        ResourceUtils.readText("/assets/skyblockcollectiontracker/FAQ.md")
            .lineSequence()
            .filterNot { it.trimStart().startsWith("#") }
            .map { line ->
                if (line.isBlank() || line.trim() == "---") ""
                else line.trimEnd()
                    .replace("**", "")
                    .replace("`", "")
            }
            .toList()
    }

    override val contentHeight: Int
        get() = RenderUtils.getFaqHeight(faqLines)

    override fun extractRenderState(context: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, a: Float) {
        super.extractRenderState(context, mouseX, mouseY, a)

        val screenWidth = ScaleUtils.scaledWidth
        val overlayWidth = screenWidth / 2

        val startX = (screenWidth - overlayWidth) / 2

        context.scissor(startX, contentTop, startX + overlayWidth, contentBottom) {
            RenderUtils.renderFaqLines(
                context,
                faqLines,
                startX,
                contentTop - scrollOffset,
                overlayWidth,
                contentTop,
                contentBottom - contentTop
            )
        }
    }
}