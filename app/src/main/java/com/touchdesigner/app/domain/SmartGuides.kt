package com.touchdesigner.app.domain

import kotlin.math.abs

/**
 * Represents an alignment guide for smart guides feature.
 */
data class AlignmentGuide(
    val type: GuideType,
    val position: Float,  // x for vertical, y for horizontal
    val sourceEdge: Edge,
    val targetEdge: Edge,
    val targetObjectId: String? = null
)

enum class GuideType {
    VERTICAL,   // Vertical line (x position)
    HORIZONTAL  // Horizontal line (y position)
}

enum class Edge {
    LEFT, CENTER_X, RIGHT,
    TOP, CENTER_Y, BOTTOM
}

/**
 * Smart guides calculator for object alignment.
 */
object SmartGuidesCalculator {
    
    private const val SNAP_THRESHOLD = 8f  // pixels
    
    /**
     * Calculates alignment guides for the given object against all other objects.
     * 
     * @param draggedObject The object being dragged
     * @param otherObjects All other objects on canvas (excluding dragged object)
     * @param canvasCenterX Center X of canvas for center alignment
     * @param canvasCenterY Center Y of canvas for center alignment
     * @return List of alignment guides
     */
    fun calculateGuides(
        draggedObject: DesignObject,
        otherObjects: List<DesignObject>,
        canvasCenterX: Float = 0f,
        canvasCenterY: Float = 0f
    ): List<AlignmentGuide> {
        val guides = mutableListOf<AlignmentGuide>()
        
        // Edges of dragged object
        val draggedEdges = getEdges(draggedObject)
        
        // Check alignment with other objects
        otherObjects.forEach { target ->
            val targetEdges = getEdges(target)
            
            // Check vertical alignments (x-axis)
            Edge.entries.filter { it == Edge.LEFT || it == Edge.CENTER_X || it == Edge.RIGHT }.forEach { sourceEdge ->
                Edge.entries.filter { it == Edge.LEFT || it == Edge.CENTER_X || it == Edge.RIGHT }.forEach { targetEdge ->
                    val sourcePos = draggedEdges[sourceEdge]!!
                    val targetPos = targetEdges[targetEdge]!!
                    
                    if (abs(sourcePos - targetPos) < SNAP_THRESHOLD) {
                        guides.add(AlignmentGuide(
                            type = GuideType.VERTICAL,
                            position = targetPos,
                            sourceEdge = sourceEdge,
                            targetEdge = targetEdge,
                            targetObjectId = target.id
                        ))
                    }
                }
            }
            
            // Check horizontal alignments (y-axis)
            Edge.entries.filter { it == Edge.TOP || it == Edge.CENTER_Y || it == Edge.BOTTOM }.forEach { sourceEdge ->
                Edge.entries.filter { it == Edge.TOP || it == Edge.CENTER_Y || it == Edge.BOTTOM }.forEach { targetEdge ->
                    val sourcePos = draggedEdges[sourceEdge]!!
                    val targetPos = targetEdges[targetEdge]!!
                    
                    if (abs(sourcePos - targetPos) < SNAP_THRESHOLD) {
                        guides.add(AlignmentGuide(
                            type = GuideType.HORIZONTAL,
                            position = targetPos,
                            sourceEdge = sourceEdge,
                            targetEdge = targetEdge,
                            targetObjectId = target.id
                        ))
                    }
                }
            }
        }
        
        // Check canvas center alignment
        val draggedCenterX = draggedEdges[Edge.CENTER_X]!!
        val draggedCenterY = draggedEdges[Edge.CENTER_Y]!!
        
        if (abs(draggedCenterX - canvasCenterX) < SNAP_THRESHOLD) {
            guides.add(AlignmentGuide(
                type = GuideType.VERTICAL,
                position = canvasCenterX,
                sourceEdge = Edge.CENTER_X,
                targetEdge = Edge.CENTER_X,
                targetObjectId = null  // Canvas center
            ))
        }
        
        if (abs(draggedCenterY - canvasCenterY) < SNAP_THRESHOLD) {
            guides.add(AlignmentGuide(
                type = GuideType.HORIZONTAL,
                position = canvasCenterY,
                sourceEdge = Edge.CENTER_Y,
                targetEdge = Edge.CENTER_Y,
                targetObjectId = null  // Canvas center
            ))
        }
        
        return guides
    }
    
    /**
     * Calculates snap adjustment based on guides.
     * Returns (deltaX, deltaY) to snap to guides.
     */
    fun calculateSnapAdjustment(
        guides: List<AlignmentGuide>,
        draggedObject: DesignObject
    ): Pair<Float, Float> {
        if (guides.isEmpty()) return Pair(0f, 0f)
        
        val edges = getEdges(draggedObject)
        var deltaX = 0f
        var deltaY = 0f
        
        // Find the strongest snap (closest guide)
        val verticalGuides = guides.filter { it.type == GuideType.VERTICAL }
        val horizontalGuides = guides.filter { it.type == GuideType.HORIZONTAL }
        
        // Snap to vertical guide
        verticalGuides.firstOrNull()?.let { guide ->
            val currentPos = edges[guide.sourceEdge]!!
            deltaX = guide.position - currentPos
        }
        
        // Snap to horizontal guide
        horizontalGuides.firstOrNull()?.let { guide ->
            val currentPos = edges[guide.sourceEdge]!!
            deltaY = guide.position - currentPos
        }
        
        return Pair(deltaX, deltaY)
    }
    
    /**
     * Gets all edge positions for a design object.
     */
    private fun getEdges(obj: DesignObject): Map<Edge, Float> {
        return mapOf(
            Edge.LEFT to obj.x,
            Edge.CENTER_X to obj.x + obj.width / 2,
            Edge.RIGHT to obj.x + obj.width,
            Edge.TOP to obj.y,
            Edge.CENTER_Y to obj.y + obj.height / 2,
            Edge.BOTTOM to obj.y + obj.height
        )
    }
}

/**
 * Data class for spacing indicators showing equal spacing between objects.
 */
data class SpacingIndicator(
    val isHorizontal: Boolean,
    val start: Float,
    val end: Float,
    val position: Float,  // y for horizontal spacing, x for vertical
    val spacing: Float
)
