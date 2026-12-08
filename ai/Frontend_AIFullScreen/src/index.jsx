import { useState } from 'react'
import s from 'src/static/index.module.scss'

export default (props) => {
  const [ uploadFileList, setUploadFileList ] = useState([])
  
  const { LazyPlugin } = livecloud
  const { initialValues: { plugin: { response: { data } } } } = props

  window.aiChangesAIUploadList = ({ uploadFileList }) => {
    setUploadFileList(uploadFileList)
  }
  const param = {
    isOpen:       true,
    type:         'independent',
    pagePosition: 'absolute',
    uploadFileList,
    ...data
  }
  return (
    <div className={s.root}>
      <LazyPlugin
        pluginUri='livecloud/server/plugins/product/ai'
        {...param}
      />
    </div>
  )
}
