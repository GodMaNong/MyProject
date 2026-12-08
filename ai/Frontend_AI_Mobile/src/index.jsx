import { Page } from './page'

export default livecloud.mountedLazyPlugin((props) => {

  return (
    <Page {...props} />
  )
}, {
  depends: [ 'SearchInput', 'Video' ]
})
