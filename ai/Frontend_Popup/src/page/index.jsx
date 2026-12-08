import { usePageUtils } from './page.utils'
import s from './page.module.scss'

const { LazyPlugin } = livecloud

export function Page(props) {

  const {
  } = usePageUtils(props)

  const param = {
    hideMenu:       true,
    hideSessionBar: true,
    type:           'independent',
    ...props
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