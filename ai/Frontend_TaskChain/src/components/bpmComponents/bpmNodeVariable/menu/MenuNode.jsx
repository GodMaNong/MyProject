import { useState } from 'react'
import { Accordion, AccordionSummary, AccordionDetails, IconButton } from '@livebos/ui'
import { SvgIcon } from '@livebos/core'
import clsx from 'clsx'
import { MODE, OPERATE_TYPE } from 'src/utils/constants'
import { useStyle } from './styles'

/** 节点类型 */
export const NODE_TYPE = {
  /** 目录 */
  FOLDER:   0,
  /** 文档 */
  DOCUMENT: 1
}

const { LazyPlugin } = livecloud
export function MenuNode(props) {

  const { nodeData, layer, insertAtCursor, close, parentName } = props
  const { children = [], value, name, id } = nodeData

  const s = useStyle()

  // 面板是否展开
  const [ unfold, setUnfold ] = useState(false)

  /**
   * 点击箭头展开的事件
   * 设置record就行
  */
  function handleExpand(e) {
    e.stopPropagation()
    setUnfold(!unfold)
  }

  const handleClick = (e) => {
    e.stopPropagation()
    if (layer === 0) return
    insertAtCursor('${' + id + '.' + value + '}')
    close()
  }

  return (
    <Accordion
      key={name}
      TransitionProps={{ unmountOnExit: true }}
      expanded={unfold}
      square
      id={name}
      className={s.bpmNodeVariableAccordionRoot}
    >
      <AccordionSummary
        id={name}
        className={`${clsx(
          s.bpmNodeVariableAccordionSummaryRoot
        )}`}
        classes={{ content: s.bpmNodeVariableMenuContent }}
        style={{
          paddingLeft: 12 * layer
        }}
      >
        <div
          onClick={handleExpand}
          className={`b-fx ${s.bpmNodeVariableFolderIcon}`}
        >
          {
            children?.length > 0 &&
            (
              unfold ?
                <IconButton>
                  <SvgIcon name='arrow-down' className={s.bpmNodeVariableLineDown}
                  />
                </IconButton>
                :
                <IconButton>
                  <SvgIcon name='arrow-down' className={s.bpmNodeVariableLineRight} />
                </IconButton>
            )
          }
        </div>
        <span className={s.bpmNodeVariableFileTitle} onClick={handleClick}>{layer === 0 ? name : value}</span>
      </AccordionSummary>
      <AccordionDetails className={s.bpmNodeVariableAccordionDetail}>
        {
          children?.map(node => (
            <MenuNode
              key={node.name}
              parentName={parentName}
              nodeData={node}
              layer={layer + 1}
              insertAtCursor={insertAtCursor}
              close={close}
            />
          ))
        }
      </AccordionDetails>
    </Accordion >
  )
}