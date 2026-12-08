/* eslint-disable*/
import { lighten, makeStyles } from '@livebos/ui'

export const useStyle = makeStyles((theme) => {

  const main = theme.palette.primary.main

  return {
    historyListMenuContent: {
      padding: '0px 6px  0px 0px !important',
      margin: '0px !important',
      height: '2.25rem',
      display: 'flex',
      alignItems: 'center'
    },
    // 手风琴
    historyListAccordionRoot: {
      boxShadow: 'none',
      margin: '0 !important',
      background: 'transparent',
      // minWidth: 'calc(100% - 0.25rem)',
      width: '100%',
      '&::before': {
        display: 'none !important'
      },
      wordBreak: 'break-all'
    },
    // 手风琴标题
    historyListAccordionSummaryRoot: {
      minHeight: 'auto !important',
      background: 'transparent',
      width: '100%',
      paddingRight: '0px !important',
      '&:hover': {
        borderRadius: 3,
        background: ' #4C4D4F',
      },
      '& .lb-MuiAccordionSummary-content': {
        width: '100%'
      }
    },
    historyListFolderIcon: {
      width: '1.5rem',
      minWidth: '1.5rem',
      height: '1.5rem',
      '&>button': {
        paddingLeft: '5px !important'
      }
    },
    // 手风琴内容
    historyListAccordionDetail: {
      display: 'block !important',
      padding: '0 !important',
      marginTop: '0 !important',
      width: '100%'
    },
    historyListLineDown: {
      fontSize: '0.5rem',
      fill: '#E5EAF3'
    },
    historyListLineRight: {
      transform: 'rotate(-90deg)',
      fontSize: '0.5rem',
      fill: '#E5EAF3'
    },
    historyListFileTitle: {
      lineHeight: '2.25rem',
      fontSize: 'var(--font-size-main)',
      whiteSpace: 'nowrap',
      display: 'flex',
      width: '100%',
      color: '#E5EAF3',
      alignItems: 'center',
      justifyContent: 'space-between'
    },
    historyListFileTitleSub: {
      lineHeight: '2.25rem',
      fontSize: 'var(--font-size-describe)',
      whiteSpace: 'nowrap',
      display: 'flex',
      width: '100%',
      color: '#E5EAF3',
      alignItems: 'center',
      justifyContent: 'space-between'
    }
  }
}, { name: 'LBMenuContent' })