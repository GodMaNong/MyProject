import React from 'react'
import { Dialog, DialogContent, DialogTitle, DialogActions } from '@livebos/core'
import { Slide } from '@livebos/ui'
import { I18NS } from 'src/utils/i18ns'
import s from './previewCode.module.scss'

const Transition = React.forwardRef(function Transition(
  props,
  ref
) {
  return <Slide direction='up' ref={ref} {...props} />
})

export function PreviewCodeDialog({
  previewCode,
  open,
  handleClose
}) {
  return (
    <Dialog
      open={open}
      TransitionComponent={Transition}
      onClose={handleClose} 
      initSize={{
        width:  '100vw',
        height: '100vh' // 建议增加高度以显示完整登录表单
      }}
    >
      <DialogTitle style={{ cursor: 'move' }} id='draggable-dialog-title'>
        {I18NS.PREVIEW}
      </DialogTitle>
      <DialogContent>
        <div className={s.previewCode}>
          {/* 使用 dangerouslySetInnerHTML 渲染 HTML 字符串 */}
          <iframe
            srcDoc={previewCode}
            style={{
              width:        '100%',
              height:       '100%',
              border:       'none'
            }}
            title={I18NS.PREVIEW}
            sandbox='allow-scripts allow-same-origin'
          />
        </div>
      </DialogContent>
    </Dialog>
  )
}