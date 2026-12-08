import { useEffect, useState, useRef, useContext } from 'react'
import { getBezierPath } from 'react-flow-renderer'
import { NodeContext } from 'src/utils'

/** 运行运动轨迹组件（单个箭头沿路径移动） */
export function AnimatedEdge({
  id,
  sourceX,
  sourceY,
  targetX,
  targetY,
  sourcePosition,
  targetPosition,
  style = {},
  markerEnd,
  animated,
  duration = 2000, // 运动周期（毫秒）
  arrowSize = 8     // 箭头大小
}) {
  const { onEdgeClick } = useContext(NodeContext)
  const [ arrowPos, setArrowPos ] = useState({ x: sourceX, y: sourceY, angle: 0 })
  const startTimeRef = useRef(performance.now())
  const animationRef = useRef()
  const tempPathRef = useRef(null)

  const edgePath = getBezierPath({
    sourceX,
    sourceY,
    sourcePosition,
    targetX,
    targetY,
    targetPosition
  })

  useEffect(() => {
    if (!animated) return

    // 创建临时 path 元素用于计算
    const tempPath = document.createElementNS('http://www.w3.org/2000/svg', 'path')
    tempPath.setAttribute('d', edgePath)
    tempPathRef.current = tempPath
    const pathLength = tempPath.getTotalLength()

    const animate = (now) => {
      const elapsed = (now - startTimeRef.current) % duration
      const progress = elapsed / duration
      const distance = progress * pathLength

      // 获取当前点
      const currentPoint = tempPath.getPointAtLength(distance)

      // 获取稍前一点的位置（用于计算角度）
      const lookahead = Math.min(10, pathLength - distance)
      const nextDistance = distance + lookahead
      const nextPoint = nextDistance <= pathLength
        ? tempPath.getPointAtLength(nextDistance)
        : tempPath.getPointAtLength(pathLength)

      // 计算角度（弧度转度数）
      const dx = nextPoint.x - currentPoint.x
      const dy = nextPoint.y - currentPoint.y
      const angle = Math.atan2(dy, dx) * (180 / Math.PI)

      setArrowPos({
        x:     currentPoint.x,
        y:     currentPoint.y,
        angle: angle
      })

      animationRef.current = requestAnimationFrame(animate)
    }

    animationRef.current = requestAnimationFrame(animate)

    return () => {
      if (animationRef.current) cancelAnimationFrame(animationRef.current)
    }
  }, [ animated, duration, edgePath ])

  const handleSelectEdge = (event, id) => {
    onEdgeClick(event, id)
  }

  return (
    <>
      {/* 透明宽路径 - 用于扩大点击区域 */}
      <path
        id={id}
        style={{
          stroke:        'transparent',
          strokeWidth:   20, // 宽点击区域
          fill:          'none',
          pointerEvents: 'stroke',
          cursor:        'pointer'
        }}
        d={edgePath}
        onClick={(e) => handleSelectEdge(e, id)}
      />

      {/*  实际可见的线 */}
      <path
        style={{
          ...style,
          strokeWidth: 0.5,
          fill:        'none'
        }}
        className='react-flow__edge-path'
        d={edgePath}
        markerEnd={markerEnd}
      />

      {/* 运动的箭头（三角形） */}
      {animated && (
        <g
          transform={`translate(${arrowPos.x}, ${arrowPos.y}) rotate(${arrowPos.angle})`}
        >
          {/* 箭头三角形 */}
          <polygon
            points={`0,0 ${-arrowSize},${-arrowSize / 3} ${-arrowSize},${arrowSize / 3}`}
            fill='#7B68EE'
            stroke='none'
          />
        </g>
      )}
    </>
  )
}