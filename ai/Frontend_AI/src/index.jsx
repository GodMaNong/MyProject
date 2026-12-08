import { useEffect } from 'react'
import { Page } from './page'
import 'src/static/css/index.css'

export default livecloud.mountedLazyPlugin((props) => {

  useEffect(() => {
    if (!window.globalEventBus) {
      window.globalEventBus = {
        events: {},
        publish(event, data) {
          if (this.events[event]) {
            this.events[event].forEach(callback => callback(data))
          }
        },
        subscribe(event, callback) {
          if (!this.events[event]) {
            this.events[event] = []
          }
          this.events[event].push(callback)
          return () => this.unsubscribe(event, callback)
        },
        unsubscribe(event, callback) {
          if (this.events[event]) {
            this.events[event] = this.events[event].filter(cb => cb !== callback)
          }
        }
      }
    }
  }, [ props?.subscribeKey ])
  return (
    <Page {...props} />
  )
}, {
  depends: [ 'Input', 'Textarea', 'Video' ]
})