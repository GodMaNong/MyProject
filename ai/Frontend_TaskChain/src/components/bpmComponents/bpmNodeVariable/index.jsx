import { useRef, useContext, useState } from 'react'
import { getUpstreamNodesData, NodeContext } from 'src/utils'
import { ButtonBase, Popover } from '@livebos/ui'
import { MenuNode } from './menu/MenuNode'
import { I18NS } from 'src/utils/i18ns'
import s from './bpmNodeVariable.module.scss'

const { LazyPlugin, icons: { SvgIcon } } = livecloud
/**
 * 节点变量组件
 * @param {*} props 
 * @returns 
 */
export function BpmNodeVariable(props) {
  const { data, updateSelectedNode, defaultValue, type } = props
  const { globalParams, selectedNode, nodes, edges } = useContext(NodeContext)

  /** 获取节点变量 */
  const nodeVariables = selectedNode ? getUpstreamNodesData(selectedNode.id, nodes, edges, false, globalParams) : []
  const [ text, setText ] = useState(data?.length > 0 ? data : (defaultValue ?? ''))
  const [ anchorEl, setAnchorEl ] = useState(null)
  const textareaRef = useRef(null)

  /** 插入文本到光标位置或末尾 */
  const insertAtCursor = (insertText) => {
    const textarea = textareaRef.current
    if (!textarea) return

    // 如果当前没有焦点或者起始和结束位置都是0且没选择文本，可判定为无光标/未激活
    let start = textarea.selectionStart
    let end = textarea.selectionEnd

    // 当 selectionStart/End 不可用或两者都为0且文本框内容不为空（部分浏览器未聚焦时都是0），当做“追加到最后”
    if (start === undefined || (start === 0 && end === 0 && document.activeElement !== textarea)) {
      const newText = text + insertText
      setText(newText)
      handleChangeSelectedNode(newText)
      // 光标移到末尾
      setTimeout(() => {
        textarea.focus()
        textarea.selectionStart = newText.length
        textarea.selectionEnd = newText.length
      }, 0)
      return
    }

    const newText = text.substring(0, start) + insertText + text.substring(end)

    setText(newText)
    handleChangeSelectedNode(newText)
    setTimeout(() => {
      const newCursorPos = start + insertText.length
      textarea.selectionStart = newCursorPos
      textarea.selectionEnd = newCursorPos
      textarea.focus()
    }, 0)
  }
  /** 修改选中节点变量值 */
  const handleChangeSelectedNode = (newText) => {
    const newOperate = selectedNode.data.operate?.map(item => {
      if (item.name == props.name) {
        return { ...item, data: newText }
      } else {
        return item
      }
    })
    const newData = { ...selectedNode.data, operate: newOperate }
    updateSelectedNode({ ...selectedNode, data: newData })
  }

  /**
 * 根据点号路径，从 JSON 树结构中查找并拼接描述文字
 * @param {Array} tree - 您提供的 JSON 数组
 * @param {string} template - 包含 ${...} 占位符的模板字符串，如 "${start.message} ${start.fileUrl}"
 * @returns {string} 替换后的文字
 */
  function parseTemplate(tree, template) {
    // 构建映射表：key 为 "父节点id.子节点name"
    const map = {}
    tree.forEach(parent => {
      // 用父节点的 id 作为标识（如果没有 id，退而求其次用 name）
      const parentKey = parent.children?.[0]?.id || parent.name
      if (parent.children && Array.isArray(parent.children)) {
        parent.children.forEach(child => {
          // key = "父节点id.子节点name"
          // const key = `${parentKey}.${child.name}`
          const key = `${parentKey}.${child.value}`
          map[key] = child.description
        })
      }
    })
    // 替换模板中的占位符，并用逗号分隔
    const results = []
    template.replace(/\$\{([^}]+)\}/g, (match, path) => {
      // path 例如 "start.message"
      if (map[path] !== undefined) {
        results.push(map[path])
        return map[path]
      }
      // 找不到则保留原样
      results.push(match)
      return match
    })

    // 返回用逗号分隔的结果
    return results.join('，')
  }

  return <div className={`b-fx b-fx-col ${s.root}`}>
    <div className={s.toolBar}>
      <ButtonBase className={`b-fx b-j-c ${s.button}`} onClick={(e) => setAnchorEl(anchorEl ? null : e.currentTarget)}>
        <SvgIcon href='#LiveCloud-common-tianjia' fill='#E5EAF3' size='0.875rem' />
        {I18NS.NODE_VARIABLE}
      </ButtonBase>
    </div>
    <Popover
      open={Boolean(anchorEl)}
      anchorEl={anchorEl}
      onClose={() => setAnchorEl(null)}
      className={s.bpmPopover}
      anchorOrigin={{
        vertical:   'bottom',
        horizontal: 'right'
      }}
      transformOrigin={{
        vertical:   'top',
        horizontal: 'right'
      }}
    >
      {
        nodeVariables?.length > 0 ?
          nodeVariables?.map((item, index) => (
            <MenuNode
              key={index}
              nodeData={item}
              layer={0}
              parentName={item.name}
              insertAtCursor={insertAtCursor}
              close={() => setAnchorEl(null)}
            />
          ))
          :
          <livecloud.icons.EmptyIcon className={s.emptyIcon} />
      }
    </Popover>
    <div className={s.textAreaContainer}>
      <textarea
        ref={textareaRef}
        value={text}
        onChange={(e) => {
          setText(e.target.value)
          const newOperate = selectedNode.data.operate?.map(item => {
            if (item.name == props.name) {
              return { ...item, data: e.target.value }
            } else {
              return item
            }
          })
          const newData = { ...selectedNode.data, operate: newOperate }
          updateSelectedNode({ ...selectedNode, data: newData })
        }}
      />
    </div>
    {text?.length > 0 && <div className={s.textDescription}>{parseTemplate(nodeVariables, text)}</div>}
  </div>
}