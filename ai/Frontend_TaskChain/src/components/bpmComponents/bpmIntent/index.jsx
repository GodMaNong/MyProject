import { useContext, useEffect, useRef, useState } from 'react'
import { ButtonBase, Drawer, Tooltip } from '@livebos/ui'
import { INTENT_MODEL_PARAM_COMPONENT_TYPES } from 'src/utils/constants'
import { Input } from './intentComponents/input'
import { Case } from './intentComponents/case'
import { NodeContext } from 'src/utils'
import { I18NS } from 'src/utils/i18ns'
import { BpmModel } from 'src/components/bpmModel'
import s from './bpmIntent.module.scss'

const { LazyPlugin, icons: { SvgIcon } } = livecloud
/** 意图组件 */
export function BpmIntent(props) {
  const { containerRect, data: initialData = [], operate: initialOperate, updateSelectedNode } = props

  const { selectedNode, edges, onEdgeClick } = useContext(NodeContext)
  const [ open, setOpen ] = useState(false)
  const [ data, setData ] = useState(initialData ?? [])
  const [ operate, setOperate ] = useState(initialOperate)
  const [ updateIndex, setUpdateIndex ] = useState(null)

  const [ openDrawer, setOpenDrawer ] = useState(false)
  const [ drawerIndex, setDrawerIndex ] = useState(null)

  const dataRef = useRef(data)

  useEffect(() => {
    dataRef.current = data
  }, [ data ])

  /** 确认配置抽屉 */
  const handleDrawerConfirm = () => {
    // 遍历提示
    function validateArraySequential(arr) {
      if (!Array.isArray(arr)) return false

      const errorMessages = operate?.map(item => `${item.description}${I18NS.NOT_EMPTY}`)

      for (let i = 0; i < arr.length; i++) {
        // 只校验前 errorMessages.length 个元素
        if (i >= errorMessages.length) break

        const item = arr[i]
        let isEmpty = false

        if (item.value === undefined || item.value === null) {
          isEmpty = true
        } else if (typeof item.value === 'string') {
          isEmpty = item.value.trim() === ''
        } else if (Array.isArray(item.value)) {
          // 数组类型：只要长度大于 0 就算有值
          isEmpty = item.value.length === 0 || item.value?.every(t => t.value?.length === 0)
        } else {
          isEmpty = false
        }

        if (isEmpty) {
          livecloud.tip.error(errorMessages[i])
          return false
        }
      }

      return true
    }

    validateArraySequential(operate)

    // 判断所有operate里value是否都填写了，如果value是数组判断数组里value字段是否都填写了
    const isAllFilled = operate?.every(item => {
      if (livecloud.isArray(item.value)) {
        return item.value?.some(t => t.value?.length > 0)
      } else {
        return item.value?.length > 0
      }
    })
    if (isAllFilled) {
      updateSelectedNodeData({ val: operate })
      // 如果 updateIndex 存在则修改对应项，否则追加
      if (updateIndex !== null) {
        setData(prevData => prevData?.map((item, i) => i === updateIndex ? operate : item))
        setUpdateIndex(null)
      } else {
        setData(prevData => prevData?.length > 0 ? [ ...prevData, operate ] : [ operate ])
      }
      setOpen(false)
    }
  }

  /** 更新参数配置 */
  const updateConfigData = ({ value, index }) => {
    const newConfigData = operate?.map((item, i) => i === index ? { ...item, value } : item)
    setOperate(newConfigData)
  }
  /** 参数配置渲染的组件 */
  const renderParamConfig = (item, index) => {
    const type = parseFloat(item.type)
    switch (type) {
      case INTENT_MODEL_PARAM_COMPONENT_TYPES.TEXT:
        return <Input {...item} index={index} updateConfigData={updateConfigData} updateIndex={updateIndex} />
      case INTENT_MODEL_PARAM_COMPONENT_TYPES.CASE:
        return <Case {...item} index={index} updateConfigData={updateConfigData} updateIndex={updateIndex} />
      default:
        return console.error(`未适配类型${type}组件`)
    }
  }

  /** 删除意图 判断当前点击项是否已被使用了如果是需要弹窗是否删除*/
  const handleDelData = (e, index) => {
    e.stopPropagation()
    setDrawerIndex(index)
    const currentNodeId = selectedNode?.id
    // 找到当前选中节点的所有出边
    const currentEdges = edges?.filter(item => item.source === currentNodeId)
    // 如果当前选中节点有出边，提示用户不能删除
    const name = `out${index + 1}`
    const temp = currentEdges?.filter(item => item.sourceHandle === name)
    if (temp?.length > 0) {
      setOpenDrawer(true)
    } else {
      handleSubmit()
    }
  }
  /** 确认删除接口*/
  const handleSubmit = () => {
    setOpenDrawer(false)
    setData(prevData => {
      const temp = prevData?.filter((item, i) => i !== drawerIndex)
      updateSelectedNodeData({ val: temp, isDel: true })
      return temp
    })
  }

  /** 取消删除抽屉 */
  const handleCancel = () => {
    setOpenDrawer(false)
  }

  /** 更新意图  */
  const handleUpdate = (e, index) => {
    e.stopPropagation()
    setUpdateIndex(index)
    setOpen(true)
    setOperate(dataRef.current[index])
  }

  /** 更新选中节点数据 */
  const updateSelectedNodeData = ({ val, isDel = false }) => {
    const newOperate = selectedNode.data.operate?.map(item => {
      if (item.name == props.name) {
        let newData
        if (isDel) {
          newData = val
        } else if (updateIndex !== null) {
          // 编辑模式：修改对应索引的项
          newData = item.data?.map((item, i) => i === updateIndex ? val : item)
        } else {
          // 新增模式：追加数据
          newData = item.data?.length > 0 ? [ ...item.data, val ] : [ val ]
        }
        return { ...item, data: newData }
      } else {
        return item
      }
    })
    const newData = { ...selectedNode.data, operate: newOperate }
    updateSelectedNode({ ...selectedNode, data: newData })
  }

  /** 点击选中意图 */
  const handleClick = (e, index) => {
    e.stopPropagation()
    const currentNodeId = selectedNode?.id
    // 找到当前选中节点的所有出边
    const currentEdges = edges?.filter(item => item.source === currentNodeId)
    // 如果当前选中节点有出边，提示用户不能删除
    const name = `out${index + 1}`
    const temp = currentEdges?.filter(item => item.sourceHandle === name)
    if (temp?.length > 0) {
      onEdgeClick(e, temp[temp.length - 1]['id'], 'multi')
    }
  }
  // ========== 新增：抽屉位置调整 ==========
  useEffect(() => {
    if (!containerRect || !open) return

    const timer = setTimeout(() => {
      const drawerElement = document.getElementById('bpmIntentDrawer')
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
  
  return <div className={s.root}>
    <div className={`b-fx b-fx-col ${s.content}`}>
      {
        data?.length > 0 && data?.map((item, index) => (
          <div
            key={index}
            className={s.contentItem}
            onClick={(e) => handleClick(e, index)}
          >
            {
              item?.map((t, i) => (
                <div key={`${index}-${i}`} className={livecloud.isArray(t.value) ? s.caseInfo : s.contentItemInfo}>
                  {
                    livecloud.isArray(t.value) ?
                      <div key={`${index}-${i}`} className={s.desLabel}>
                        <div>{t.value?.map(l => l.value)?.join(';')}</div>
                        <div className={s.paramConfig}>
                          <SvgIcon href='#LiveCloud-common-bianji' size='0.875rem' fill='#3b82f6' onClick={(e) => handleUpdate(e, index)} />
                          <SvgIcon href='#LiveCloud-common-shanchu' size='0.875rem' fill='red' onClick={(e) => handleDelData(e, index)} />
                        </div>
                      </div>
                      :
                      <div key={`${index}-${i}`} className={s.label}>
                        <div>{`${i === 0 ? `${index + 1} | ${t.value}` : t.value}`}</div>
                      </div>
                  }
                </div>
              ))
            }
          </div>
        ))
      }
    </div>
    <ButtonBase className={`b-fx b-j-c ${s.addButton}`} onClick={() => setOpen(true)}>
      <SvgIcon href='#LiveCloud-common-tianjia' fill='#fff' size='0.875rem' />
      {I18NS.ADD_INTENT}
    </ButtonBase>
    <Drawer
      anchor={'right'}
      id='bpmIntentDrawer'
      open={open}
    >
      <div className={`b-fx b-fx-col ${s.IntentDrawer}`}>
        <div className={`b-fx ${s.IntentHead}`}>
          <div>{I18NS.EDIT_INTENT}</div>
          <SvgIcon href='#LiveCloud-common-guanbi-2' fill='#fff' size='0.875rem' onClick={() => setOpen(false)} />
        </div>
        <div className={`b-fx b-fx-col ${s.IntentContent}`}>
          {
            operate.map((item, index) => (
              <div key={index} className={s.IntentContentItem}>
                <div className={s.label}>
                  {item.description}
                  <span>*</span>
                </div>
                <div className={s.paramConfig}>
                  {renderParamConfig(item, index)}
                </div>
              </div>
            ))
          }
        </div>
        <div className={`b-fx ${s.IntentDrawerFooter}`}>
          <ButtonBase onClick={() => setOpen(false)}>{I18NS.CANCEL}</ButtonBase>
          <ButtonBase onClick={() => handleDrawerConfirm()}>{I18NS.CONFIRM}</ButtonBase>
        </div>
      </div>
    </Drawer>
    <BpmModel
      open={openDrawer}
      handleSubmit={handleSubmit}
      handleCancel={handleCancel}
      msg={I18NS.DELETE_CONFIRM}
    />
  </div>
}