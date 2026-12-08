import { Page } from './page'
import { I18NS } from './utils/i18ns'

export default livecloud.mountedLazyPlugin((props) => {

  const {
    i18ns,
    response: {
      data
    }
  } = props.initialValues.plugin
 
  // 国际化
  I18NS.i18ns = i18ns

  return (
    <Page {...data} />
  )
}, {
  depends: [ 'Input' ]
})