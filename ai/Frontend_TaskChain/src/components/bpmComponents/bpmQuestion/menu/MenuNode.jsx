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

  const {  nodeData, layer, onChange, close } = props
  const { children = [], value, name, description  } = nodeData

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
    onChange(nodeData)
    close()
  }

  return (
    <Accordion
      key={name}
      TransitionProps={{ unmountOnExit: true }}
      expanded={unfold}
      square
      id={name}
      className={s.bpmQuestionAccordionRoot}
    >
      <AccordionSummary
        id={name}
        className={`${clsx(
          s.bpmQuestionAccordionSummaryRoot
        )}`}
        classes={{ content: s.bpmQuestionMenuContent }}
        style={{
          paddingLeft: 12 * layer
        }}
      >
        <div
          onClick={handleExpand}
          className={`b-fx ${s.bpmQuestionFolderIcon}`}
        >
          {
            children?.length > 0 && 
            (
              unfold ?
                <IconButton>
                  <SvgIcon name='arrow-down' className={s.bpmQuestionLineDown}
                  />
                </IconButton>
                :
                <IconButton>
                  <SvgIcon name='arrow-down' className={s.bpmQuestionLineRight} />
                </IconButton>
            )
          }
        </div>
        <span className={s.bpmQuestionFileTitle} onClick={handleClick}>{layer === 0 ? name : value}</span>
      </AccordionSummary>
      <AccordionDetails className={s.bpmQuestionAccordionDetail}>
        {
          children?.map(node => (
            <MenuNode
              key={node.name}
              nodeData={node}
              layer={layer + 1}
              onChange={onChange}
              close={close}
            />
          ))
        }
      </AccordionDetails>
    </Accordion >
  )
}