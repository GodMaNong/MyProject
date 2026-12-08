import { Page } from './page'

export default livecloud.mountedLazyPlugin((props) => {

  const { response } = props

  return (
    <Page {...response}/>
  )
}, {
  depends: [ ]
})