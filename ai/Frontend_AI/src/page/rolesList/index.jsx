import { useRolesListUtils } from './rolesList.utils'
import { lighten } from '@livebos/ui'
import { CREATOR_ID } from 'src/utils/contants'
import { I18NS } from 'src/utils/i18ns'
import s from './rolesList.module.scss'

export const RolesList = (props) => {
  const mainColor = livecloud.phoenixReduxStore.getState().themes.theme.palette.primary.main

  const { LazyPlugin, icons: { SvgIcon } } = livecloud

  const { currentRole, isDefaultColorPage, handleCloseBottom, tags } = props

  const { state, actions } = useRolesListUtils({ ...props })

  const { selectedTags, roleList, searchText, tagList } = state

  const { handleActor, handleTagToggle, handleSearchChange } = actions

  return (
    <div className={`b-fx b-fx-col ${s.root}`} style={{
      borderTop:     isDefaultColorPage ? '1px solid var(--border)' : '',
      borderBottom:  !isDefaultColorPage ? '1px solid var(--border)' : '',
      paddingTop:    isDefaultColorPage ? 'var(--spacing)' : 0,
      paddingBottom: !isDefaultColorPage ? 'var(--spacing)' : 0
    }}>
      <div className={`b-fx ${s.listArea}`}>
        <div className={s.tagArea}>
          {
            tagList?.map((tag, index) => (
              <div
                key={tag}
                className={s.tagItem}
                style={{
                  background: selectedTags.includes(tag) ? `${lighten(mainColor, 0.9)}` : '#f0f2f5',
                  color:      selectedTags.includes(tag) ? 'var(--primary-main)' : 'var(--text-primary)'
                }}
                onClick={() => handleTagToggle(tag)}
              >
                {tags?.filter(t=>t.code === tag)?.[0]?.name || tag}
              </div>
            ))
          }
        </div>
        <div className={`b-fx ${s.searchArea}`}>
          <LazyPlugin.Input
            placeholder={I18NS.THE_ASSISTANT_NAME}
            closeSearch={true}
            value={searchText}
            onChange={handleSearchChange}
          />
          <SvgIcon
            href='#LiveCloud-common-guanbi-2'
            size='1.5rem'
            fill='var(--dark-screen-svg-color,#333)'
            onClick={() => handleCloseBottom()}
            className={s.closeIcon}
          />
        </div>
      </div>
      <div className={s.roleArea}>
        {
          roleList?.map((item, index) => (
            <div
              key={index}
              className={`b-fx ${s.listItem}`}
              style={{
                display:     item.checked ? 'flex' : 'none',
                color:       currentRole?.id === item.id && 'var(--dark-screen-hover-text, var(--primary-main))',
                borderColor: currentRole?.id === item.id && 'var(--dark-screen-divider,var(--primary-main))'
              }}
              onClick={() => handleActor(item)}
            >
              {
                item.id === CREATOR_ID ? <SvgIcon
                  href={item?.icon}
                  size='2.3rem'
                  fill={item.id === CREATOR_ID && '#DAECFF'}
                />
                  :
                  <div className={s.img}>
                    <img src={item?.picture} />
                  </div>
              }
              <div className={s.itemName} title={item.name}>
                {item.name}
              </div>
            </div>
          ))
        }
      </div>
    </div>
  )
}