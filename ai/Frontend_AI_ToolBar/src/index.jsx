import { useState } from 'react'
import ReactDOM from 'react-dom'
import { ButtonBase, Tooltip } from '@livebos/ui'
import { PAGE_MODE } from './utils'
import s from 'src/static/index.module.scss'

export default (props) => {
  const [ isOpen, setIsOpen ] = useState(false)
  const [ uploadFileList, setUploadFileList ] = useState([])

  const callback = (status) => {
    setIsOpen(status)
  }
  window.aiChangesAIUploadList = ({ uploadFileList }) => {
    setUploadFileList(uploadFileList)
  }
  const param = {
    isOpen,
    callback,
    uploadFileList,
    mode: props?.item?.attribute
  }
  window.livecloud.closeAI = () => {
    setIsOpen(false)
  }
  const toolTipName = livecloud.phoenixReduxStore.getState().welcome?.title?.iconItems?.filter(t => t?.plugin === 'livecloud/server/plugins/product/toolbar/ai')[0]?.text

  return (
    <>
      <Tooltip
        title={toolTipName}
      >
        <ButtonBase onClick={() => {
          if (props?.item?.attribute === PAGE_MODE.COLOR) {
            livecloud.open(`${livecloud.basename}/livecloud/ui.pagex?event=ai.ui`, 0, { title: 'AI' })
          } else {
            setIsOpen(true)
          }
        }} className={`lb-MuiIconButton-root lb-LBHeaderIconButton-root ${s.btn}`}>
          <livecloud.icons.SvgIcon
            href='#LiveCloud-common-aizhushou'
            size='1.5rem'
          />
        </ButtonBase>
      </Tooltip>
      {
        isOpen &&
        ReactDOM.createPortal(
          <livecloud.LazyPlugin
            pluginUri='livecloud/server/plugins/product/ai'
            {...param}
          />,
          top?.document.body
        )
      }
    </>
  )
}