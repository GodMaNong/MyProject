import { Popover } from '@livebos/ui'
import { MORE_OPTION } from 'src/utils/contants'
import { I18NS } from 'src/utils/i18ns'
import s from './morePopper.module.scss'

const { icons: { SvgIcon } } = livecloud

/** 更多的下拉弹窗 */
export function MorePopper({ isModal, handleChoseType, handleCloseMore, anchorElMore }) {

  const list = [
    { name: I18NS.NEW_SESSION, icon: '#LiveCloud-znzs-xinjianduihua', type: MORE_OPTION.ADD },
    { name: I18NS.ASSISTANT_DETAILS, icon: '#LiveCloud-znzs-zhulixiangqing', type: MORE_OPTION.DETAIL },
    { name: I18NS.HISTORICAL_DIALOGUE, icon: '#LiveCloud-znzs-lishiduihua', type: MORE_OPTION.HISTORY },
    { name: I18NS.CREATION_ASSISTANT, icon: '#LiveCloud-znzs-chuangjianzhuli', type: MORE_OPTION.CREATOR }
  ]

  return (
    <Popover
      anchorEl={anchorElMore}
      className={isModal ? s.modalAiMorePopper : s.aiMorePopper}
      open={Boolean(anchorElMore)}
      onClose={handleCloseMore}
      anchorOrigin={{
        vertical:   'bottom',
        horizontal: 'right'
      }}
      transformOrigin={{
        vertical:   'top',
        horizontal: 'right'
      }}
    >
      <div className={s.aiMoreList}>
        {
          list.map((item, index) => {
            return (
              <div
                key={index}
                className={s.item}
                onClick={() => handleChoseType(item.type)}
              >
                <SvgIcon
                  href={item.icon}
                  size='0.9375rem'
                  fill='#999' />
                <div className={`b-ellipsis ${s.itemName}`}>{item.name}</div>
              </div>
            )
          })
        }
      </div>
    </Popover>
  )
}