import { Popover } from 'lb-mobile-webui'
import { MORE_OPTION, UPLOAD_TYPE } from 'src/utils/contants'
import { I18NS } from 'src/utils/i18ns'
import s from './uploadPopper.module.scss'

const { icons: { SvgIcon } } = livecloud

/** 更多的下拉弹窗 */
export function UploadPopper({ openFile, handleOpenFile, handleUpload }) {

  const list = [
    { name: '图片', icon: 'LiveCloud-znzs-aikuozhan-tupian', type: UPLOAD_TYPE.PICTURE },
    { name: '本地文件', icon: 'LiveCloud-znzs-aikuozhan-lianjie', type: UPLOAD_TYPE.FILE }
  ]
  const handleClick = (e, item) => {
    document.getElementById(`${item.type === UPLOAD_TYPE.FILE ? 'aiUploadFile' : 'aiUploadPicture'}`).click()
  }

  return (
    <Popover
      anchorEl={openFile}
      className={s.AIUploadPopper}
      open={Boolean(openFile)}
      onClose={(e) => handleOpenFile(e, 'close')}
      anchorOrigin={{
        vertical:   'top',
        horizontal: 'right'
      }}
      transformOrigin={{
        vertical:   'bottom',
        horizontal: 'right'
      }}
    >
      <div className={s.AIUploadOperateBox}>
        {
          list?.map((item, index) => {
            return (
              <div key={index} className={`b-fx ${s.operateItem}`} onClick={(e) => handleClick(e, item)} >
                <SvgIcon href={`#${item.icon}`} size='1rem'/>
                <input
                  id={item.type === UPLOAD_TYPE.FILE ? 'aiUploadFile' : 'aiUploadPicture'}
                  type='file'
                  accept={item.type === UPLOAD_TYPE.FILE ? '*' : 'image/*'}
                  onChange={(e) => handleUpload(e, item.type)} />
                <span>{item.name}</span>
              </div>
            )
          })
        }
      </div>
    </Popover>
  )
}