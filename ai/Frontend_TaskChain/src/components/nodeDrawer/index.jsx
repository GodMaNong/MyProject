import { useContext, useEffect, useRef, useState } from 'react'
import { ButtonBase, Drawer } from '@livebos/ui'
import { COMPONENT_TYPES } from 'src/utils/constants'
import { BpmTextarea } from '../bpmComponents/bpmTextarea'
import { BpmInput } from '../bpmComponents/bpmInput'
import { BpmSelectSingle } from '../bpmComponents/bpmSelectSingle'
import { BpmSwitch } from '../bpmComponents/bpmSwitch'
import { BpmMarkDown } from '../bpmComponents/bpmMarkDown'
import { BpmModelRender } from '../bpmComponents/bpmModelRender'
import { BpmInputVariable } from '../bpmComponents/bpmInputVariable'
import { BpmOutputField } from '../bpmComponents/bpmOutputField'
import { BpmSelectList } from '../bpmComponents/bpmSelectList'
import { BpmQuestion } from '../bpmComponents/bpmQuestion'
import { BpmConditionBranch } from '../bpmComponents/bpmConditionBranch'
import { BpmNodeVariable } from '../bpmComponents/bpmNodeVariable'
import { BpmIntent } from '../bpmComponents/bpmIntent'
import { BpmGlobalVariable } from '../bpmComponents/bpmGlobalVariable'
import { BpmLoopInput } from '../bpmComponents/bpmLoopInput'
import { I18NS } from 'src/utils/i18ns'
import { NodeContext } from 'src/utils'
import { BpmLoopBody } from '../bpmComponents/bpmLoopBody'
import s from './nodeDrawer.module.scss'

const { icons: { SvgIcon } } = livecloud

export function NodeDrawer(props) {
  const { open, selectedNode, onCancelClick, handleDrawerConfirm, reactFlowWrapper } = props

  const { setRunDrawerType, isRunDrawer, runUrl } = useContext(NodeContext)

  const drawerRef = useRef(null)

  // 添加加载状态
  const [ iframeLoading, setIframeLoading ] = useState(true)
  
  // 获取页面容器元素信息
  const [ containerRect, setContainerRect ] = useState(null)

  useEffect(() => {
    // 当 open 或 runOpen 任一为 true 时执行
    if (!reactFlowWrapper?.current) return
    if (!open) return // 两个都为 false 时才返回

    const timer = setTimeout(() => {
      const drawerElement = drawerRef.current
      const containerElement = reactFlowWrapper.current

      if (drawerElement && containerElement) {
        const containerRect = containerElement.getBoundingClientRect()

        const paperElement = drawerElement.querySelector('.MuiDrawer-paper')
        if (paperElement) {
          paperElement.style.top = `${containerRect.top}px`
          paperElement.style.height = `${containerRect.height}px`
          paperElement.style.right = 'auto'
          paperElement.style.left = `${containerRect.right}px`
          paperElement.style.transform = 'none'
        }

        const children = paperElement?.children || drawerElement.children
        if (children[0]) {
          children[0].style.top = `${containerRect.top}px`
          children[0].style.left = `${containerRect.left}px`
        }

        if (children[2]) {
          children[2].style.top = `${containerRect.top}px`
          children[2].style.height = `${containerRect.height}px`
        }
        setContainerRect({
          left:   containerRect.left,
          top:    containerRect.top,
          right:  containerRect.right,
          height: containerRect.height
        })
      }
    }, 50)

    return () => clearTimeout(timer)
  }, [ open, reactFlowWrapper ]) // 依赖项保持不变

  const renderComponentByType = ({ data, type }) => {
    switch (type) {
      case COMPONENT_TYPES.TEXT:
        return <BpmTextarea {...props}  {...data} />
      case COMPONENT_TYPES.INPUT:
        return <BpmInput {...props} {...data} />
      case COMPONENT_TYPES.SELECT_SINGLE:
        return <BpmSelectSingle {...props} {...data} />
      case COMPONENT_TYPES.SWITCH:
        return <BpmSwitch {...props} {...data} />
      case COMPONENT_TYPES.MD:
        return <BpmMarkDown {...props} {...data} />
      case COMPONENT_TYPES.NODE_VARIABLE:
        return <BpmNodeVariable {...props} {...data} />
      case COMPONENT_TYPES.MODEL_RENDER:
        return <BpmModelRender {...props} {...data} containerRect={containerRect} />
      case COMPONENT_TYPES.INPUT_VARIABLE:
        return <BpmInputVariable {...props} {...data} />
      case COMPONENT_TYPES.OUTPUT_FIELD:
        return <BpmOutputField {...props} {...data} />
      case COMPONENT_TYPES.SELECT_LIST:
        return <BpmSelectList {...props} {...data} />
      case COMPONENT_TYPES.GLOBAL_VARIABLE:
        return <BpmGlobalVariable {...props} {...data} />
      case COMPONENT_TYPES.LOOP_INPUT:
        return <BpmLoopInput {...props} {...data} />
      case COMPONENT_TYPES.QUESTION:
        return <BpmQuestion {...props} {...data} />
      case COMPONENT_TYPES.CONDITION_BRANCH:
        return <BpmConditionBranch {...props} {...data} />
      case COMPONENT_TYPES.INTENT:
        return <BpmIntent {...props} {...data} containerRect={containerRect} />
      case COMPONENT_TYPES.LOOP_BODY:
        return <BpmLoopBody {...props} {...data} containerRect={containerRect} />
      default:
        return console.error(`未适配类型${type}组件`)
    }
  }

  // 需要竖向排列的组件类型
  const verticalComponentTypes = [
    COMPONENT_TYPES.INPUT_VARIABLE,
    COMPONENT_TYPES.MD,
    COMPONENT_TYPES.NODE_VARIABLE,
    COMPONENT_TYPES.SELECT_LIST,
    COMPONENT_TYPES.OUTPUT_FIELD,
    COMPONENT_TYPES.CONDITION_BRANCH,
    COMPONENT_TYPES.LOOP_INPUT,
    COMPONENT_TYPES.GLOBAL_VARIABLE
  ]
  // iframe 加载完成回调
  const handleIframeLoad = () => {
    setIframeLoading(false)
  }

  return <Drawer
    anchor={'right'}
    open={open}
    ref={drawerRef}  // 使用 ref
    id='aiFlowDrawer'
  >
    {
      isRunDrawer ?
        <div className={`b-fx b-fx-col ${s.nodeRunDrawer}`}>
          <div className={`b-fx ${s.drawerRunHeader}`}>
            <SvgIcon href='#LiveCloud-common-guanbi-2' fill='#333' size='1.6rem' onClick={() => {
              onCancelClick()
              setTimeout(() => {
                setRunDrawerType(false)
                setIframeLoading(true) // 重置加载状态
              }, 800)
            }} />
          </div>

          {/* 加载状态 */}
          {iframeLoading && (
            <div className={s.iframeLoading}>
              <livecloud.icons.Spin />
            </div>
          )}
          <iframe
            src={runUrl}
            onLoad={handleIframeLoad}
            style={{
              opacity:    iframeLoading ? 0 : 1,
              transition: 'opacity 0.3s ease'
            }}
          />
        </div>
        :
        (
          <div className={`b-fx b-fx-col ${s.nodeDrawer}`}>
            <div className={`b-fx ${s.drawerHeader}`}>
              <div className='b-ellipsis' title={selectedNode?.data?.label}>{selectedNode?.data?.label}</div>
              <SvgIcon href='#LiveCloud-common-guanbi-2' fill='#E5EAF3' size='1rem' onClick={onCancelClick} />
            </div>
            <div className={`b-fx b-fx-col ${s.drawerContent}`}>
              {selectedNode?.data?.operate?.map((res, index) => (
                <div key={index} className={`b-fx ${s.resourceItem}`}
                  style={{
                    display:       res?.visible == false && 'none',
                    flexDirection: verticalComponentTypes.includes(res.type) ? 'column' : 'row'
                  }}
                >
                  <div
                    className={s.resourceLabel}
                    style={{
                      width: verticalComponentTypes.includes(res.type) ? '100%' : '5rem'
                    }}
                  >
                    {res.label}
                  </div>
                  <div
                    className={s.resourceComponent}
                  >
                    {renderComponentByType({ data: res, type: res.type })}
                  </div>
                </div>
              ))}
            </div>
            <div className={`b-fx ${s.drawerFooter}`}>
              <ButtonBase onClick={onCancelClick}>{I18NS.CANCEL}</ButtonBase>
              <ButtonBase onClick={handleDrawerConfirm}>{I18NS.CONFIRM}</ButtonBase>
            </div>
          </div>
        )
    }
  </Drawer>
}