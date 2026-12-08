import { useState } from 'react'
import { Accordion, AccordionSummary, AccordionDetails, IconButton } from '@livebos/ui'
import { SvgIcon } from '@livebos/core'
import clsx from 'clsx'
import { MODE, OPERATE_TYPE } from 'src/utils/constants'
import { useStyle } from './styles'

const { LazyPlugin } = livecloud
export function MenuNode(props) {

  const { nodeData, onChange, layer, parentName } = props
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
    onChange(value)
  }

  return (
    <Accordion
      key={name}
      TransitionProps={{ unmountOnExit: true }}
      expanded={unfold}
      square
      id={name}
      className={s.accordionRoots}
    >
      <AccordionSummary
        id={name}
        className={`${clsx(
          s.accordionSummaryRoots
        )}`}
        classes={{ content: s.menuContents }}
        style={{
          paddingLeft: 12 * layer
        }}
      >
        <div
          onClick={handleExpand}
          className={`b-fx ${s.folderIcons}`}
        >
          {
            children?.length > 0 &&
            (
              unfold ?
                <IconButton>
                  <SvgIcon name='arrow-down' className={s.lineDowns}
                  />
                </IconButton>
                :
                <IconButton>
                  <SvgIcon name='arrow-down' className={s.lineRights} />
                </IconButton>
            )
          }
        </div>
        <span className={s.fileTitles} onClick={handleClick}>{value}</span>
      </AccordionSummary>
      <AccordionDetails className={s.accordionDetails}>
        {
          children?.map(node => (
            <MenuNode
              key={node.name}
              parentName={parentName}
              nodeData={node}
              layer={layer + 1}
              onChange={onChange}
            />
          ))
        }
      </AccordionDetails>
    </Accordion >
  )
}