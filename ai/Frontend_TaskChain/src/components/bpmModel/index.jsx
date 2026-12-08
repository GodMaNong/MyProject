import { useState } from 'react'
import { ButtonBase, Dialog } from '@livebos/ui'
import { I18NS } from 'src/utils/i18ns'
import s from './bpmModel.module.scss'

const { icons: { SvgIcon } } = livecloud
export function BpmModel({ handleSubmit, handleCancel, msg, open }) {

  const [ fullscreen, setFullscreen ] = useState(false)

  return (
    <Dialog
      open={open}
    >
      <div className={s.bpmModelRoot}>
        <div className={`b-fx ${s.bpmModelTitle}`}>
          {I18NS.TIP}
        </div>
        <div className={`b-fx ${s.bpmModelContent}`}>
          <SvgIcon href='#LiveCloud-common-tishi' size='0.9375rem' fill='red' />
          {msg}
        </div>
        <div className={`b-fx ${s.bpmModelFooter}`}>
          <ButtonBase onClick={handleCancel}>{I18NS.CANCEL}</ButtonBase>
          <ButtonBase onClick={handleSubmit}>{I18NS.CONFIRM}</ButtonBase>
        </div>
      </div>
    </Dialog>
  )
}