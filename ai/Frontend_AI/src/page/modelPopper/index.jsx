import { Popover } from '@livebos/ui'
import s from './modelPopper.module.scss'

const { icons: { SvgIcon } } = livecloud

/** 更多的下拉弹窗 */
export function ModelPopper({ isModal, handleChangeModel, handleClickModel, currentModel, anchorElModel, modelArr }) {
  return (
    <Popover
      anchorEl={anchorElModel}
      className={isModal ? s.modelAIpopper : s.aiModelPopper}
      open={Boolean(anchorElModel)}
      onClose={(e) => handleClickModel(e, false)}
      anchorOrigin={{
        vertical:   'top',
        horizontal: 'left'
      }}
      transformOrigin={{
        vertical:   'bottom',
        horizontal: 'left'
      }}
    >
      <div className={s.aiModelList}>
        {
          modelArr?.map((item, index) => {
            return (
              <div
                key={index}
                className={s.item}
                style={{ backgroundColor: currentModel === item && ' var(--dark-screen-active-bg,#F7F9FC)' }}
                onClick={() => handleChangeModel(item)}
              >
                <div className={`b-ellipsis ${s.itemName}`}>{item}</div>
              </div>
            )
          })
        }
      </div>
    </Popover>
  )
}