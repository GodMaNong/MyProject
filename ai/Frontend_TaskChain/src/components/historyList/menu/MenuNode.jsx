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

  const { nodeData, layer, selectVersion, currentVersion, parentIndex, arrowClick = true, setShowHistoryTooltip } = props
  const { children = [], value, label, id } = nodeData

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
    if (layer === 0 && !arrowClick) return
    selectVersion(nodeData)
    setShowHistoryTooltip(false)
  }

  return (
    <Accordion
      key={label}
      TransitionProps={{ unmountOnExit: true }}
      expanded={unfold}
      square
      id={label}
      className={s.historyListAccordionRoot}
    >
      <AccordionSummary
        id={label}
        className={`${clsx(
          s.historyListAccordionSummaryRoot
        )}`}
        classes={{ content: s.historyListMenuContent }}
        style={{
          paddingLeft: 12 * layer
        }}
      >
        <div
          onClick={handleExpand}
          className={`b-fx ${s.historyListFolderIcon}`}
        >
          {
            children?.length > 0 &&
            (
              unfold ?
                <IconButton>
                  <SvgIcon name='arrow-down' className={s.historyListLineDown}
                  />
                </IconButton>
                :
                <IconButton>
                  <SvgIcon name='arrow-down' className={s.historyListLineRight} />
                </IconButton>
            )
          }
        </div>
        <span
          className={s.historyListFileTitle}
          onClick={handleClick}
          style={{
            color:  currentVersion === value ? '#3b82f6' : '#fff',
            cursor: arrowClick ? 'pointer' : 'default'
          }}
        >
          {label}
          {/* {
            layer === 0 && showTitle?.length > 0 && <div className={s.historyListFileTitleSub} >{`【${showTitle}】`}</div>
          } */}
        </span>
      </AccordionSummary >
      <AccordionDetails className={s.historyListAccordionDetail}>
        {
          children?.map((node, index) => (
            <MenuNode
              key={`${parentIndex}-${index}`}
              nodeData={node}
              layer={layer + 1}
              setShowHistoryTooltip={setShowHistoryTooltip}
              selectVersion={selectVersion}
              currentVersion={currentVersion}
            />
          ))
        }
      </AccordionDetails>
    </Accordion >
  )
}