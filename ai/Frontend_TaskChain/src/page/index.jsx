import { useCallback, useEffect, useRef, useState } from 'react'
import ReactFlow, {
  Background,
  MiniMap,
  addEdge,
  useNodesState,
  useEdgesState,
  useReactFlow,
  ReactFlowProvider
} from 'react-flow-renderer'
import 'react-flow-renderer/dist/style.css'
import { CustomPortNode } from 'src/components/customPortNode'
import { AnimatedEdge } from 'src/components/animatedEdge'
import { NodeDrawer } from 'src/components/nodeDrawer'
import { generateHandlePositions, getDefaultValue, NodeContext, processOutputField, processVisibleWhen } from 'src/utils'
import { CustomControls } from 'src/components/CustomControls'
import { BpmModel } from 'src/components/bpmModel'
import { I18NS } from 'src/utils/i18ns'
import s from './page.module.scss'

// 节点组件注册
const nodeTypes = {
  customPort: CustomPortNode
}
// 轨迹组件注册
const edgeTypes = {
  animated: AnimatedEdge
}

export function Page(props) {
  return (
    <ReactFlowProvider>
      <FlowDiagram  {...props} />
    </ReactFlowProvider>
  )
}

// 添加状态管理
function FlowDiagram(props) {
  const { containerRect, globalParams = [], onlineId: initialOnlineId, runUrl, initialNodes, initialEdges, i18ns, setAllNodes, allNodes, linkId, versionId } = props
  // 处理初始nodes将所以节点里operate的output里value都添加随机值当做默认值，避免空值导致的错误
  const _initialNodes = getDefaultValue(initialNodes)
  const [ nodes, setNodes, onNodesChange ] = useNodesState(_initialNodes)
  const [ edges, setEdges, onEdgesChange ] = useEdgesState(initialEdges)
  const [ selectedNode, setSelectedNode ] = useState(null)
  const [ selectedEdge, setSelectedEdge ] = useState(null)
  const [ open, setOpen ] = useState(false)
  const [ isLocked, setIsLocked ] = useState(false)
  // 导出的版本id
  const [ exportVersionId, setExportVersionId ] = useState(versionId)
  // 流程图刷新key
  const [ flowKey, setFlowKey ] = useState(0)

  // 监听del按钮事件弹窗
  const [ openDrawer, setOpenDrawer ] = useState(false)

  // 运行弹窗还是节点弹窗
  const [ isRunDrawer, setRunDrawerType ] = useState(false)
  // 上架需要用的版本id
  const [ uploadVersionId, setUpUploadVersionId ] = useState(versionId)
  // 上架需要用的onlineId
  const [ onlineId, setOnlineId ] = useState(initialOnlineId)

  // 添加React Flow容器引用
  const reactFlowWrapper = useRef(null)

  // 存储节点和边到全局，供导出使用
  window.__reactFlowNodes = nodes
  window.__reactFlowEdges = edges
  // 在React Flow组件中添加
  const { getNode, project, getZoom, getViewport, getTransform } = useReactFlow()

  // 添加拖拽节点事件处理拖拽放置 
  const onDrop = useCallback((event) => {
    event.preventDefault()
    event.stopPropagation() // 添加这行，阻止事件冒泡
    const reactFlowBounds = reactFlowWrapper.current.getBoundingClientRect()

    // 获取所有坐标信息
    const mouseX = event.clientX
    const mouseY = event.clientY
    const containerLeft = reactFlowBounds.left
    const containerTop = reactFlowBounds.top
    const relativeX = mouseX - containerLeft
    const relativeY = mouseY - containerTop

    const zoom = getZoom()
    const viewport = getViewport()
    const position = {
      x: (relativeX - viewport.x) / zoom,
      y: (relativeY - viewport.y) / zoom
    }
    try {
      const nodeData = JSON.parse(event.dataTransfer.getData('application/reactflow'))
      const newNode = {
        id:   `${nodeData.id}-${Date.now()}`,
        type: nodeData.type || 'customPort',
        position,
        data: nodeData.data
      }

      setNodes((nds) => nds.concat(newNode))
    } catch (error) {
      console.error('拖拽数据解析失败:', error)
    }
  }, [ setNodes, project, getZoom, getViewport, getTransform ])

  // 添加拖拽节点事件处理
  const onDragOver = useCallback((event) => {
    event.preventDefault()
    event.dataTransfer.dropEffect = 'move'
  }, [])

  // 添加默认连接线样式
  const defaultEdgeOptions = {
    // animated: false, // 必须关闭动画
    style: {
      stroke:           '#e5e7eb',    // 线条颜色
      strokeWidth:      0.5,         // 线条宽度
      strokeDasharray:  '0',   // 实线（关键！）
      strokeDashoffset: '0',  // 实线偏移
      fill:             'none'            // 无填充
    },
    markerEnd: {
      type:  'arrowclosed',    // 箭头类型
      color: '#7B68EE'        // 箭头颜色
    }
  }

  // 添加连接事件处理
  const onConnect = useCallback(({ source, target, sourceHandle, targetHandle }) => {
    if (isLocked) return
    if (source && target) {
      const newEdge = {
        id:       `${source}-${target}`,
        source,
        target,
        sourceHandle,
        targetHandle,
        animated: false, // 开启动画
        style:    {
          stroke:          '#d5d5d5',
          strokeWidth:     1,
          strokeDasharray: '0'
        },
        type: 'animated' // 添加这一行类型连接线
      }
      setEdges((eds) => addEdge(newEdge, eds))
      // 连线的时候这里添加当前走到的节点id的样式
      const targetNode = getNode(target)
      if (targetNode) {
        // 创建新的节点对象，而不是直接修改
        const updatedNode = {
          ...targetNode,
          data: {
            ...targetNode.data
            // style: {
            //   border:       '1.5px solid #517CF4', // 修复边框样式
            //   borderRadius: 'var(--border-radius)' // 修复圆角样式
            // }
          }
        }
        // 更新节点
        setNodes((nds) => nds.map(node => node.id === target ? updatedNode : node))
      }
    }
  }, [ setNodes, setEdges, isLocked, getNode, selectedEdge ])

  // 添加节点点击事件处理
  const onNodeClick = useCallback((event, node) => {
    setSelectedEdge(null)
    // 如果是终止不打开弹窗
    if (node.data?.id === 'terminate') {
      return
    }

    // 处理 visibleWhen 和 output 字段
    const processedOperate = processOutputField(processVisibleWhen(node.data.operate))
    const processedData = { ...node.data, operate: processedOperate }

    // 意图和条件新增handlePosition节点
    let newNode
    if (node.data?.id === 'intentRecognition' || node.data?.id === 'ifConditionJudge') {
      const handlePositions = generateHandlePositions({ ...node, data: processedData }, 100)
      newNode = { ...node, data: { ...processedData, handlePositions: handlePositions } }
    } else {
      newNode = { ...node, data: processedData }
    }

    setSelectedNode(newNode)
    setOpen(true)
  }, [])
  // 添加边点击事件处理
  const onEdgeClick = useCallback((event, edgeID, type = 'single') => {
    event.stopPropagation() // 阻止事件冒泡
    setSelectedNode(null)
    if (type === 'single') {
      // 如果点击的是已经选中的边，取消选中
      const _selectedEdge = selectedEdge && selectedEdge === edgeID ? null : edgeID
      setSelectedEdge(_selectedEdge)

      // 修改edges，将选中的边的样式设置为选中样式，其他边的样式设置为默认样式
      const _edges = edges.map(e => ({
        ...e,
        style: {
          ...e.style,
          stroke: e.id === _selectedEdge ? '#517CF4' : '#d5d5d5'
        }
      }))
      setEdges(_edges)
    } else {
      // 选中当前边及其下游所有节点和边
      // 1. 获取当前边的目标节点
      const currentEdge = edges.find(e => e.id === edgeID)
      if (!currentEdge) return

      // 2. 递归获取所有下游节点ID（从指定节点开始）
      const getDownstreamNodes = (nodeId, visited = new Set()) => {
        // 防止循环引用
        if (visited.has(nodeId)) return []
        visited.add(nodeId)

        // 查找所有以当前节点为source的边
        const childEdges = edges.filter(e => e.source === nodeId)
        const childNodeIds = childEdges.map(e => e.target)

        let allNodes = [ ...childNodeIds ]

        // 递归查找每个子节点的下游
        childNodeIds.forEach(childId => {
          const descendants = getDownstreamNodes(childId, visited)
          allNodes = [ ...allNodes, ...descendants ]
        })

        return allNodes
      }

      // 3. 获取所有下游节点（从当前边的target开始）
      const downstreamNodes = getDownstreamNodes(currentEdge.target)
      const allRelatedNodes = [ currentEdge.target, ...downstreamNodes ]

      // 4. 获取所有相关的边
      // 包括：当前边 + 所有连接相关节点的边（source和target都在相关节点列表中）
      const relatedEdgeIds = edges
        .filter(e =>
          e.id === edgeID ||
          (allRelatedNodes.includes(e.source) && allRelatedNodes.includes(e.target))
        )
        .map(e => e.id)

      // 5. 更新边的样式
      const _edges = edges.map(e => ({
        ...e,
        style: {
          ...e.style,
          stroke: relatedEdgeIds.includes(e.id) ? '#517CF4' : '#d5d5d5'
        }
      }))
      setEdges(_edges)

      // 6. 更新选中的边（可以保持第一条边的选中状态）
      setSelectedEdge(edgeID)
      onCancelClick()
      onPaneClick()
    }
  }, [ selectedEdge, edges ])

  // 添加点击画布事件处理
  const onPaneClick = useCallback(() => {
    setSelectedNode(null)
  }, [])
  // 添加点击关闭弹窗处理
  const onCancelClick = useCallback(() => {
    setOpen(false)
  }, [])

  // 点击确定按钮
  const handleDrawerConfirm = useCallback(() => {
    const newNodes = nodes?.map(node => {
      if (node.id === selectedNode?.id) {
        return { ...node, data: { ...node.data, ...selectedNode.data, label: selectedNode.data?.operate?.filter(t => t.name == 'name')?.[0]?.data ?? selectedNode.data.label } }
      }
      return node
    })
    setNodes(newNodes)
    setSelectedNode(null)
    onCancelClick()
  }, [ selectedNode ])

  // 修改选中节点里组件值
  const updateSelectedNode = useCallback((value) => {
    const processedOperate = processOutputField(processVisibleWhen(value.data.operate))
    const processedData = { ...value.data, operate: processedOperate }

    // 意图和条件新增handlePosition节点
    if (value.data?.id === 'intentRecognition' || value.data?.id === 'ifConditionJudge') {
      const handlePositions = generateHandlePositions({ ...value, data: processedData }, 100)
      setSelectedNode({ ...value, data: { ...processedData, handlePositions: handlePositions } })
    } else {
      setSelectedNode({ ...value, data: processedData })
    }
  }, [ selectedNode ])

  // 监听del按钮事件删除选中节点
  const deleteSelectedNode = useCallback(() => {
    // 如果弹窗已经关闭，不执行删除逻辑
    if (!openDrawer) return
    if (selectedNode && selectedNode?.id !== 'start') {
      setNodes((nds) => nds.filter(node => node.id !== selectedNode.id))
      setSelectedNode(null)
      onCancelClick()
    }
    // 删除选中的边
    if (selectedEdge) {
      setEdges((eds) => {
        // 先过滤掉要删除的边
        const filteredEdges = eds.filter(edge => edge.id !== selectedEdge)
        // 然后将所有剩余的边的样式重置为默认样式
        return filteredEdges.map(e => ({
          ...e,
          style: {
            ...e.style,
            stroke: '#d5d5d5'
          }
        }))
      })
      setSelectedEdge(null)
      onCancelClick()
    }
    setOpenDrawer(false)
  }, [ selectedNode, selectedEdge, openDrawer ])

  /** 打开删除弹窗 */
  const openDeleteDrawer = useCallback(() => {
    setOpenDrawer(true)
  }, [])

  /** 关闭删除弹窗 */
  const deleteDrawerClose = useCallback(() => {
    setOpenDrawer(false)
  }, [])

  useEffect(() => {
    // 监听键盘删除按钮事件
    const handleKeyDown = (event) => {
      // 监听 Delete 键和 Backspace 键
      if (event.key === 'Delete' || event.key === 'Backspace') {
        // 防止在输入框中误删
        const target = event.target
        if (target.tagName !== 'INPUT' && target.tagName !== 'TEXTAREA' && !target.isContentEditable) {
          event.preventDefault()
          selectedNode?.id !== 'start' && openDeleteDrawer()
        }
      }
    }

    window.addEventListener('keydown', handleKeyDown)

    // 组件卸载时移除监听器
    return () => {
      window.removeEventListener('keydown', handleKeyDown)
    }
  }, [ deleteSelectedNode ])

  return (
    <NodeContext.Provider value={{ globalParams, setOnlineId, setUpUploadVersionId, uploadVersionId, onlineId, setOpen, isRunDrawer, setRunDrawerType, runUrl, setFlowKey, selectedNode, i18ns, nodes, edges, onEdgeClick, setExportVersionId, setNodes, setEdges }}>
      <div className={s.root} id='task-chain-root' ref={reactFlowWrapper} style={{ height: containerRect && containerRect.height }}>
        <ReactFlow
          key={flowKey}
          minZoom={0.25}
          maxZoom={2.0}
          nodes={nodes}
          edges={edges}
          onDrop={onDrop}
          onDragOver={onDragOver}
          onNodesChange={onNodesChange}     // 节点变化事件
          onEdgesChange={onEdgesChange}     // 边变化事件
          onConnect={onConnect}             // 连接事件
          onNodeClick={onNodeClick}         // 节点点击事件
          onPaneClick={onPaneClick}         // 点击画布事件
          nodeTypes={nodeTypes}              // 节点组件
          edgeTypes={edgeTypes}              // 轨迹组件
          nodesConnectable={!isLocked}      // 控制节点连接
          edgesConnectable={!isLocked}      // 控制边的连接
          nodesDraggable={!isLocked}        // 控制节点拖动
          nodesFocusable={!isLocked}        // 控制节点焦点
          edgesFocusable={!isLocked}        // 控制边的焦点
          fitView                           // 自动适配视图
          className={s.flow}
          defaultEdgeOptions={defaultEdgeOptions} // 默认边样式
        >
          {/* 自定义控制组件 */}
          <CustomControls
            setEdges={setEdges}
            setIsLocked={setIsLocked}
            edges={edges}
            nodes={nodes}
            isLocked={isLocked}
            exportVersionId={exportVersionId}
            {...props}
          />
          {/* 背景 */}
          <Background variant='lines' gap={10} size={1} color='rgba(224,224,224,0.08)' />
          {/* 地图 */}
          <MiniMap
            nodeColor='#fff'           // 节点颜色 - 灰色
            maskColor='rgba(229,231,235,0.5)' // 遮罩颜色
            style={{
              backgroundColor: '#1E293A'  // 背景颜色 - 浅灰色
            }}
            zoomable                       // 启用缩放功能
            pannable                       // 启用平移功能
          />
        </ReactFlow>
        <NodeDrawer
          selectedNode={selectedNode}
          open={open}
          onCancelClick={onCancelClick}
          handleDrawerConfirm={handleDrawerConfirm}
          reactFlowWrapper={reactFlowWrapper}
          updateSelectedNode={updateSelectedNode}
          linkId={linkId}
        />
        <BpmModel
          open={openDrawer}
          handleSubmit={deleteSelectedNode}
          handleCancel={deleteDrawerClose}
          msg={I18NS.DELETE_CONFIRM_GENERAL}
        />
      </div>
    </NodeContext.Provider>
  )
}