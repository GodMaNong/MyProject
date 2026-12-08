import React, { useContext, useEffect, useRef, useState } from 'react'
import { Dialog, DialogContent, DialogTitle, DialogActions } from '@livebos/core'
import { ButtonBase, Drawer, Slide } from '@livebos/ui'
import { request } from 'src/apis'
import { NodeContext } from 'src/utils'
import { I18NS } from 'src/utils/i18ns'
import s from './bpmLoopBody.module.scss'

const { LazyPlugin, REQUEST_ERROR } = livecloud
/**
 * 循环体组件
 * @param {*} props 
 * @returns 
 */

export function BpmLoopBody(props) {

  const { containerRect, defaultValue, data, linkId, name, updateSelectedNode } = props
  const { i18ns, selectedNode } = useContext(NodeContext)
  const [ value, setValue ] = useState(data ?? (defaultValue ?? { id: -1, value: -1, label: I18NS.PLEASE_SELECT_MODEL }))
  const [ model, setModel ] = useState([])
  const [ open, setOpen ] = useState(false)
  const [ openDrawer, setOpenDrawer ] = useState(false)

  const [ pageData, setPageData ] = useState(null)

  // ========== 新增：表单数据状态 ==========
  const [ formData, setFormData ] = useState({
    agentCode: '',      // 智能体编号
    agentName: '',      // 智能体名称
    agentDesc: ''       // 智能体简介
  })

  // ========== 新增：校验错误状态 ==========
  const [ errors, setErrors ] = useState({
    agentCode: '',
    agentName: ''
  })

  // ========== 新增：校验函数 ==========
  const validate = () => {
    const newErrors = {
      agentCode: '',
      agentName: ''
    }

    // 校验智能体编号（必填）
    if (!formData.agentCode || formData.agentCode.trim() === '') {
      newErrors.agentCode = '请输入智能体编号'
    }

    // 校验智能体名称（必填）
    if (!formData.agentName || formData.agentName.trim() === '') {
      newErrors.agentName = '请输入智能体名称'
    }

    setErrors(newErrors)

    // 返回是否有错误（没有错误时返回 true）
    return !newErrors.agentCode && !newErrors.agentName
  }

  // ========== 新增：单个字段校验 ==========
  const validateField = (fieldName, value) => {
    if (fieldName === 'agentCode') {
      if (!value || value.trim() === '') {
        setErrors(prev => ({ ...prev, agentCode: '请输入智能体编号' }))
      } else {
        setErrors(prev => ({ ...prev, agentCode: '' }))
      }
    }
    if (fieldName === 'agentName') {
      if (!value || value.trim() === '') {
        setErrors(prev => ({ ...prev, agentName: '请输入智能体名称' }))
      } else {
        setErrors(prev => ({ ...prev, agentName: '' }))
      }
    }
  }

  // ========== 新增：输入变化处理 ==========
  const handleInputChange = (fieldName, value) => {
    setFormData(prev => ({ ...prev, [fieldName]: value }))
    // 输入时清除该字段的错误提示
    validateField(fieldName, value)
  }

  /** 获取列表 */
  const getModel = async () => {
    const res = await request(`/livecloud/operate.pagex?event=taskChain.list&id=${linkId}&node=${selectedNode.data.id}&operate=${name}`)
    if (res === REQUEST_ERROR) return
    setModel(res?.data?.map(t => ({ ...t, value: t.id })))
  }

  useEffect(() => {
    getModel()
  }, [])

  // 关闭弹窗
  const handleClose = () => {
    // 关闭时重置表单
    setFormData({ agentCode: '', agentName: '', agentDesc: '' })
    setErrors({ agentCode: '', agentName: '' })
    setOpen(false)
  }

  // ========== 修改：提交弹窗 ==========
  const handleSubmit = async () => {
    // 执行校验
    if (validate()) {
      // 校验通过，执行提交逻辑
      // 提交成功后关闭弹窗
      setOpen(false)
      // 重置表单
      setFormData({ agentCode: '', agentName: '', agentDesc: '' })
      setErrors({ agentCode: '', agentName: '' })
      const res = await request(`/livecloud/operate.pagex?event=taskChain.createLoopBody&id=${linkId}&name=${formData.agentName}&code=${formData.agentCode}&taskChainId=${formData.agentDesc}`)
      if (res === REQUEST_ERROR) return
      getModel()
    }
  }

  // 点击查看
  const handleView = async () => {
    setOpenDrawer(true)
    const res = await request(`/livecloud/operate.pagex?event=taskChain.viewLoopBody&id=${linkId}&nodeId=${selectedNode.id}&viewId=${value?.id}`)
    if (res === REQUEST_ERROR) return
    const obj = {
      initialValues: {
        plugin: {
          i18ns,
          response: res,
          containerRect
        }
      }
    }
    setPageData(obj)
  }
  // ========== 新增：抽屉位置调整 ==========
  useEffect(() => {
    if (!containerRect || !openDrawer) return

    const timer = setTimeout(() => {
      const drawerElement = document.getElementById('bpmLoopBodyDrawer')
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
  }, [ containerRect, openDrawer ]) // 依赖项保持不变

  return <div className={`b-fx ${s.root}`}>
    <LazyPlugin.Select
      options={model}
      value={value}
      placeholder={I18NS.PLEASE_SELECT}
      className='bpmPopover'
      onChange={(val) => {
        setValue(val)
        const newOperate = selectedNode.data.operate?.map(item => {
          if (item.name == props.name) {
            return { ...item, data: val }
          } else {
            return item
          }
        })
        const newData = { ...selectedNode.data, operate: newOperate }
        updateSelectedNode({ ...selectedNode, data: newData })
      }}
    />
    <div className={s.addBtn} onClick={() => setOpen(true)}>{I18NS.CONTROL_ADD_AGENT}</div>
    {
      value && value?.id !== -1 && <div className={s.viewBtn} onClick={() => handleView()}>
        {I18NS.CONTROL_VIEW_AGENT}
      </div>
    }
    <Dialog
      open={open}
      TransitionComponent={Transition}
      onClose={handleClose}
      className={s.bpmLoopBodyDialog}
      initSize={{
        width: 500
      }}
    >
      <DialogTitle className={s.bpmLoopBodyDialogTitle}>
        {I18NS.ADD_AGENT}
      </DialogTitle>
      <DialogContent className={`b-fx b-fx-col ${s.bpmLoopBodyDialogContent}`}>
        {/* ========== 智能体编号（必填） ========== */}
        <div className='b-fx'>
          <div className={s.label}>
            <span>*</span>
            {I18NS.AGENT_ID}
          </div>
          <div className='b-fx b-fx-col'>
            <LazyPlugin.Input
              className={`${s.input} ${errors.agentCode ? s.error : ''}`}
              placeholder={I18NS.PLEASE_INPUT_AGENT_ID}
              closeSearch={true}
              value={formData.agentCode}
              onChange={(val) => handleInputChange('agentCode', val)}
            />
            {errors.agentCode && (
              <div className={s.errorText}>{errors.agentCode}</div>
            )}
          </div>
        </div>

        {/* ========== 智能体名称（必填） ========== */}
        <div className='b-fx'>
          <div className={s.label}>
            <span>*</span>
            {I18NS.AGENT_NAME}
          </div>
          <div className='b-fx b-fx-col'>
            <LazyPlugin.Input
              className={`${s.input} ${errors.agentName ? s.error : ''}`}
              placeholder={I18NS.PLEASE_INPUT_AGENT_NAME}
              closeSearch={true}
              value={formData.agentName}
              onChange={(val) => handleInputChange('agentName', val)}
            />
            {errors.agentName && (
              <div className={s.errorText}>{errors.agentName}</div>
            )}
          </div>
        </div>

        {/* ========== 智能体简介（非必填） ========== */}
        <div className='b-fx'>
          <div className={s.label}>
            {I18NS.AGENT_DESCRIPTION}
          </div>
          <LazyPlugin.Textarea
            className={s.textarea}
            placeholder={I18NS.PLEASE_INPUT_AGENT_DESCRIPTION}
            value={formData.agentDesc}
            onChange={(val) => handleInputChange('agentDesc', val)}
          />
        </div>
      </DialogContent>
      <DialogActions className={s.bpmLoopBodyDialogActions}>
        <ButtonBase onClick={handleClose}>
          {I18NS.CANCEL}
        </ButtonBase>
        <ButtonBase onClick={handleSubmit}>
          {I18NS.CONFIRM}
        </ButtonBase>
      </DialogActions>
    </Dialog>
    <Drawer
      anchor={'right'}
      open={openDrawer}
      onClose={() => setOpenDrawer(false)}
      id='bpmLoopBodyDrawer'
    >
      <div className={`b-fx b-j-c ${s.bpmLoopBodyDrawer}`}>
        {
          pageData && i18ns ?
            <LazyPlugin
              pluginUri={'livecloud/server/plugins/product/ai/control/taskChain'}
              {...pageData}
            />
            :
            <livecloud.icons.EmptyIcon />
        }
      </div>
    </Drawer>
  </div>
}

const Transition = React.forwardRef(function Transition(props, ref) {
  return <Slide direction='up' ref={ref} {...props} />
})