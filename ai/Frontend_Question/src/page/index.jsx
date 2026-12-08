import { usePageUtils } from './page.utils'
import s from './page.module.scss'

export function Page(props) {
  const {
  } = usePageUtils(props)
  const { select } = props

  return (
    <div className={`b-fx b-fx-col ${s.root}`} >
      {
        select?.map((item, index) => (
          <div
            key={index}
            onClick={() => window['aiTalk'](item)}
            className={`b-fx ${s.item}`}
          >
            {item}
            <livecloud.icons.SvgIcon
              href='#LiveCloud-common-youjiantou'
              size='0.75rem'
              fill='var(--text-secondary)'
            />
          </div>
        ))
      }
    </div>
  )
}