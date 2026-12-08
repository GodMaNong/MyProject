import { useMemo } from 'react'
import { request } from 'src/apis'
import {
  useReactFlow
} from 'react-flow-renderer'

/**
 * useAddNodeControls hook
 * @param {any} props
 * @returns {any}
 */
export function useAddNodeControls(props) {

  const [ state, setState, getNewState ] = livecloud.useStates({
    nodeList:     props?.allNodes?.filter(t=>t.nodeType !== 0),
    draggingItem: null,
    searchKey:    ''
  })
  const { REQUEST_ERROR } = livecloud

  const beforeSearchList = useMemo(() => 
    props?.allNodes?.filter(t => t.nodeType !== 0) || [],
  [ props?.allNodes ]
  )

  const actions = useMemo(() => new class {

    // 搜索节点
    searchNodes = (query) => {
      const trimmedQuery = query?.trim() || ''
      setState({
        searchKey: query,
        nodeList:  trimmedQuery === '' 
          ? beforeSearchList 
          : beforeSearchList.filter(nodeType => 
            nodeType.data.label?.toLowerCase().includes(trimmedQuery.toLowerCase())
          )
      })
    }

    // 拖拽开始
    handleDragStart = (e, nodeType) => {
      e.dataTransfer.setData('application/reactflow', JSON.stringify(nodeType))
      e.dataTransfer.effectAllowed = 'move'
      // 创建自定义拖拽图像
      const dragImage = document.createElement('div')
      dragImage.innerHTML = `
      <div style="
        background: ${nodeType.style?.backgroundColor};
        color: ${nodeType.style?.color};
        padding: 8px 12px;
        border-radius: 6px;
        font-size: 14px;
        box-shadow: 0 2px 8px rgba(0,0,0,0.2);
        display: flex;
        align-items: center;
        gap: 8px;
      ">
        <span>${nodeType.icon}</span>
        <span>${nodeType.label}</span>
      </div>
    `
      document.body.appendChild(dragImage)
      e.dataTransfer.setDragImage(dragImage, dragImage.offsetWidth / 2, dragImage.offsetHeight / 2)

      setTimeout(() => {
        document.body.removeChild(dragImage)
      }, 0)

      setState({
        draggingItem: nodeType
      })
    }

    // 拖拽结束
    handleDragEnd = () => {
      setState({
        draggingItem: null
      })
    }
  }, [ beforeSearchList ])

  return {
    state,
    actions,
    setState
  }
}