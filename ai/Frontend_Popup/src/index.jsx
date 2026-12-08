import { Page } from './page'

export default livecloud.mountedLazyPlugin((props) => {
  const {
    initialValues: {
      plugin: {
        response: {
          data
        }
      }
    }
  } = props

  return (
    <Page {...data} />
  )
}, {
  depends: []
})