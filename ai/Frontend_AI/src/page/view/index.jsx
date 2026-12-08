import s from './view.module.scss'

const { LazyPlugin, icons:{ SvgIcon } } = livecloud

export function View({ extension, id, url, fileName, type, size, svg, index, handleOpen }) {

  const renderComponent = () => {
    switch (type) {
      // 图片
      case 1:
        return (
          <img src={url} alt={fileName} className={s.viewImg} />
        )
      // 视频
      case 2:
        return (
          <LazyPlugin.Video src={url} id={id} />
        )
      default:
        return (
          <div
            onClick={() => handleOpen({ url, fileName, extension })}
            className={`b-fx ${s.fileItem}`}
            style={{
              cursor:     url?.length > 0 ? 'pointer' : 'default',
              marginLeft: index === 0 ? '0' : '0.5rem'
            }}
          >
            <SvgIcon href={svg} size='2.5rem' />
            <div className={s.fileinfo}>
              <div className={`b-ellipsis ${s.fileName}`} title={fileName}>{fileName}</div>
              <div className={`b-ellipsis b-fx ${s.fileSize}`} title={`${extension} ${size}`}>
                {extension?.length > 0 && <span>{extension}</span>}
                {size && <span>{size}</span>}
              </div>
            </div>
          </div>
        )
    }
  }
  return renderComponent()
}