import { useState, useRef, useEffect } from 'react'
import { useHistoryList } from './historyList.utils'
import { MenuNode } from './menu/MenuNode'
import { I18NS } from 'src/utils/i18ns'
import s from './historyList.module.scss'

const { LazyPlugin, icons: { SvgIcon } } = livecloud
export function HistoryList(props) {
  const { state, actions } = useHistoryList({ ...props })
  const { nodeList, currentVersion, onLineList, editList, loading } = state
  const { selectVersion  } = actions

  return (
    <div className={`b-fx b-fx-col ${s.addNodeControls}`}>
      {
        loading ?
          <div className={`b-fx b-j-c ${s.loading}`}>
            <livecloud.icons.Spin/>
          </div>
          :
          <>
            <div className={`b-fx b-fx-col ${s.nodeList}`}>
              <div className={s.title}>{I18NS.EDITING_AGENT}</div>
              {
                editList?.length > 0 ?
                  editList?.map((item, index) => (
                    <MenuNode
                      key={index}
                      nodeData={item}
                      layer={0}
                      parentIndex={index}
                      selectVersion={selectVersion}
                      arrowClick={false}
                      setShowHistoryTooltip={props?.setShowHistoryTooltip}
                      currentVersion={currentVersion}
                    />
                  ))
                  :
                  <div className={s.noData}>
                    <livecloud.icons.EmptyIcon />
                  </div>
              }
            </div>
            <div className={`b-fx b-fx-col ${s.nodeList}`}>
              <div className={s.title}>{I18NS.LISTED}</div>
              {
                onLineList?.length > 0 ?
                  onLineList?.map((item, index) => (
                    <MenuNode
                      key={index}
                      nodeData={item}
                      layer={0}
                      parentIndex={index}
                      selectVersion={selectVersion}
                      arrowClick={false}
                      setShowHistoryTooltip={props?.setShowHistoryTooltip}
                      currentVersion={currentVersion}
                    />
                  ))
                  :
                  <div className={s.noData}>
                    <livecloud.icons.EmptyIcon />
                  </div>
              }
            </div>
            <div className={`b-fx b-fx-col ${s.nodeList}`}>
              <div className={s.title}>{I18NS.HISTORY_VERSION}</div>
              {
                nodeList?.length > 0 ?
                  nodeList?.map((item, index) => (
                    <MenuNode
                      key={index}
                      nodeData={item}
                      layer={0}
                      parentIndex={index}
                      selectVersion={selectVersion}
                      currentVersion={currentVersion}
                      setShowHistoryTooltip={props?.setShowHistoryTooltip}
                    />
                  ))
                  :
                  <div className={s.noData}>
                    <livecloud.icons.EmptyIcon />
                  </div>
              }
            </div>
          </>
      }
    </div>
  )
}
