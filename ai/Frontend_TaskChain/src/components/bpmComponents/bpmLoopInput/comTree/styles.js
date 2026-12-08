/* eslint-disable*/
import { lighten, makeStyles } from '@livebos/ui'

export const useStyle = makeStyles((theme) => {

  const main = theme.palette.primary.main

  return {
    loopInputAccordionContainer: {
      padding: '0.3rem',
      '&:hover': {
        borderRadius: 3,
        background: 'rgba(59, 130, 246, .3)',
      },
    },
    loopInputMenuContent: {
      padding: '0px 3px  0px 0px !important',
      margin: '0px !important',
      minHeight: '2.25rem',
      gap: '0.5rem',
      display: 'flex',
      alignItems: 'center',
      flexDirection: 'column'
    },
    // 手风琴
    loopInputAccordionRoot: {
      boxShadow: 'none',
      marginTop: '0 !important',
      marginRight: '0 !important',
      marginBottom: '0 !important',
      background: 'transparent',
      // minWidth: 'calc(100% - 0.25rem)',
      width: '100%',
      '&::before': {
        display: 'none !important'
      },
      wordBreak: 'break-all',

      '& .Mui-focusVisible': {
        background: 'transparent',
      }
    },
    loopInputAccordionRootLine: {
      position: 'relative',
      '&::after': {
        content: '""',
        position: 'absolute',
        top: '2.5rem',
        left: '0',
        width: '1px',
        height: 'calc(100% - 2.5rem)',
        // background: '#4c4d4f',
        borderLeft: '1px dashed #4c4d4f',
      },
    },
    // 手风琴标题
    loopInputAccordionSummaryRoot: {
      minHeight: '3rem !important',
      background: 'transparent',
      width: '100%',
      padding: '0px ',
      // paddingRight: '0px !important',
      '& .lb-MuiAccordionSummary-content': {
        width: '100%'
      },
    },
    // 手风琴内容
    loopInputAccordionDetail: {
      display: 'block !important',
      padding: '0 !important',
      marginTop: '0 !important',
      width: '100%'
    },
    // 删除按钮
    loopInputDeleteButton: {
      cursor: 'pointer',
      padding: '0px 0.3rem',
      height: '100%',
      width: 'fit-content !important',
      border: 'none !important',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      background: 'transparent !important'
    },
    // 组件区域
    componentArea: {
      width: '100%',
      gap: '0.3rem',
      '&>div': {
        width: '100%',
        border: '1px solid #4c4d4f',
        borderRadius: 4,
        background: '#1e293a',
        height: '2.5rem',
        color: '#CFD3DC',
        '&>div[class*="select_selected"]': {
          boxShadow: '0px 0px 4px 0px #517CF4',
          borderColor: '#517CF4'
        },
        '&>input': {
          color: '#CFD3DC',

          '&::placeholder': {
            color: '#CFD3DC'
          }
        },

      }
    },
    bpmPopoverSelected: {
      '&>div': {
        '&>input': {
          color: '#CFD3DC',
          opacity: 0.5
        }
      }
    },
    addSubVariable: {
      width:'fit-content',
      cursor: 'pointer',
      color: '#517CF4',
      gap: '0.3rem',
      fontSize: '0.75rem',
      marginTop: '0.3rem',
      borderLeft: '1px dashed #4c4d4f',
    }
  }
}, { name: 'LBMenuContent' })