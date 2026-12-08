import { SalesChart } from './components/echart/SalesChart'
import s from './static/index.module.scss'

export default (props) => {
  livecloud.theme.useCssTheme()

  if (!props?.response) return null

  return (
    <div className={s.root}>
      <SalesChart data={props?.response} />
    </div>
  )
}