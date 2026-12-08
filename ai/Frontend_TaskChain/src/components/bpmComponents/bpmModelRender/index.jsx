import { useContext, useEffect, useState } from 'react'
import { ButtonBase, Drawer, Tooltip } from '@livebos/ui'
import { NodeContext } from 'src/utils'
import { request } from 'src/apis'
import { Sliders } from './paramComponents/slider'
import { AI_MODEL_PARAM_COMPONENT_TYPES } from 'src/utils/constants'
import { SwitchComponent } from './paramComponents/switch/switch'
import { Input } from './paramComponents/input'
import { Selection } from './paramComponents/selection'
import { MD } from './paramComponents/md'
import { I18NS } from 'src/utils/i18ns'
import s from './bpmModelRender.module.scss'

const { LazyPlugin, icons: { SvgIcon }, REQUEST_ERROR } = livecloud

/** （单选） 模型渲染，提示词，节点变量控件 */
export function BpmModelRender(props) {
  const { containerRect, defaultValue, data, mdData: initialMdData, configData:initialConfigData, linkId, name, updateSelectedNode } = props
  const { selectedNode } = useContext(NodeContext)
  const [ model, setModel ] = useState(null)
  const [ value, setValue ] = useState(data ?? (defaultValue ?? { id: -1, value: -1, label: I18NS.PLEASE_SELECT_MODEL }))
  const [ open, setOpen ] = useState(false)
  const [ configData, setConfigData ] = useState(initialConfigData ?? null)
  const [ mdData, setMdData ] = useState(initialMdData ?? null)

  /** 获取模型列表 */
  const getModel = async () => {
    const res = await request(`/livecloud/operate.pagex?event=taskChain.list&id=${linkId}&node=${selectedNode.data.id}&operate=${name}`)
    if (res === REQUEST_ERROR) return
    setModel(res?.data?.map(t => ({ ...t, value: t.id })))
  }

  /** 获取模型详情 */
  const getModelDetail = async () => {
    const res = await request(`/livecloud/operate.pagex?event=taskChain.listData&id=${linkId}&node=${selectedNode.data.id}&operate=${name}&data=${value.id}`)
    if (res === REQUEST_ERROR) return
    setConfigData(res?.data)
  }

  /** 更新选中节点数据 */
  const updateSelectedNodeData = ({ val, config, mdData }) => {
    const newOperate = selectedNode.data.operate?.map(item => {
      if (item.name == props.name) {
        return { ...item, data: val, configData: config, mdData }
      } else {
        return item
      }
    })
    const newData = { ...selectedNode.data, operate: newOperate }
    updateSelectedNode({ ...selectedNode, data: newData })
  }

  /** 更新参数配置 */
  const updateConfigData = ({ value, index }) => {
    const newConfigData = configData?.map((item, i) => i === index ? { ...item, value } : item)
    setConfigData(newConfigData)
  }

  /** 参数配置渲染的组件 */
  const renderParamConfig = (item, index) => {
    const type = parseFloat(item.columnType)
    switch (type) {
      case AI_MODEL_PARAM_COMPONENT_TYPES.TEXT:
        return <Input {...item} index={index} updateConfigData={updateConfigData} />
      case AI_MODEL_PARAM_COMPONENT_TYPES.SLIDER:
        return <Sliders  {...item} index={index} updateConfigData={updateConfigData} />
      case AI_MODEL_PARAM_COMPONENT_TYPES.SWITCH:
        return <SwitchComponent {...item} index={index} updateConfigData={updateConfigData} />
      case AI_MODEL_PARAM_COMPONENT_TYPES.SELECT_SINGLE:
        return <Selection {...item} index={index} updateConfigData={updateConfigData} />
      default:
        return console.error(`未适配类型${type}组件`)
    }
  }

  /** 修改md数据 */
  const updateMdData = (data) => {
    setMdData(data)
  }

  /** 确认配置抽屉 */
  const handleDrawerConfirm = () => {
    updateSelectedNodeData({ val: value, config: configData, mdData })
    setOpen(false)
  }

  useEffect(() => {
    getModel()
  }, [])

  useEffect(() => {
    if (initialConfigData?.length > 0) return
    getModelDetail()
  }, [ value?.id ])

  // ========== 新增：抽屉位置调整 ==========
  useEffect(() => {
    if (!containerRect || !open) return

    const timer = setTimeout(() => {
      const drawerElement = document.getElementById('bpmModelRenderDrawer')
      if (drawerElement) {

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
      }
    }, 50)

    return () => clearTimeout(timer)
  }, [ containerRect, open ]) // 依赖项保持不变
  
  return <>
    <div className={`b-fx ${s.root}`}>
      {
        model?.length > 0 && <LazyPlugin.Select
          options={model}
          value={value}
          className='bpmPopover'
          onChange={(val) => {
            setValue(val)
            updateSelectedNodeData({ val, config: null })
          }}
        />
      }
      <span className={s.config} onClick={() => setOpen(!open)}>{I18NS.CONFIG}</span>
    </div>
    <Drawer
      anchor={'right'}
      id='bpmModelRenderDrawer'
      open={open}
    >
      <div className={`b-fx b-fx-col ${s.configDrawer}`}>
        <div className={`b-fx ${s.configDrawerHead}`}>
          <div className='b-ellipsis'>{I18NS.ADVANCED_CONFIG}</div>
          <SvgIcon href='#LiveCloud-common-guanbi-2' fill='#E5EAF3' size='1rem' onClick={() => setOpen(false)} />
        </div>
        <div className={`b-fx b-fx-col ${s.configDrawerContent}`}>
          <div className={`b-fx ${s.configDrawerModel}`}>
            <span className={s.label}>{I18NS.MODEL_SELECT}</span>
            <LazyPlugin.Select
              options={model}
              value={value}
              className='bpmPopover'
              // className={s.bpmSelect}
              onChange={(val) => {
                setValue(val)
                updateSelectedNodeData({ val, config: null })
              }}
            />
          </div>
          <div className={s.configDrawerConfig}>
            <span className={s.label}>{I18NS.PARAM_CONFIG}</span>
            <div className={s.paramConfig}>
              {
                configData?.map((item, index) => (
                  <div key={index} className={`b-fx ${s.paramItem}`}>
                    <div className={`b-fx ${s.paramItemTitle}`}>
                      <span>{item.title}</span>
                      <Tooltip title={item.tips}>
                        <SvgIcon href='#LiveCloud-common-shuoming' fill='#E5EAF3' size='1rem' />
                      </Tooltip>
                    </div>
                    <div> {renderParamConfig(item, index)}</div>
                  </div>
                ))
              }
            </div>
          </div>
          <div className={s.modelConfig}>
            <MD toSubmit={updateMdData} value={mdData}  />
          </div>
        </div>
        <div className={`b-fx ${s.configDrawerFooter}`}>
          <ButtonBase onClick={() => setOpen(false)}>{I18NS.CANCEL}</ButtonBase>
          <ButtonBase onClick={() => handleDrawerConfirm()}>{I18NS.CONFIRM}</ButtonBase>
        </div>
      </div>
    </Drawer>
  </>
}