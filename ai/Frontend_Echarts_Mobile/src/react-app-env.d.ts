interface IProcess {
  env: {
    NODE_ENV: 'development' | 'production'
  }
}

// @ts-ignore
declare const process: IProcess

declare module 'lb-mobile-sdk/*'
declare module 'lb-mobile-sdk'

declare module 'lb-mobile-webui' {

  export const useTheme: () => IPhoenixTheme

  interface ILoopStyle {
    [x: string]: React.CSSProperties | ILoopStyle
  }

  export const makeStyles: <
    T extends Record<string, React.CSSProperties | ILoopStyle>
  >(
    params: (
      theme: IPhoenixTheme
    ) => T,
    options?: {
      name?: `LB${string}`
    }
  ) => (() => Record<keyof T, string>)

  export const withStyles: (
    params: (theme: IPhoenixTheme) => ILoopStyle,
    options?: {
      name?: `LB${string}`
    }
  ) => ((cps: any) => any)

  export const WebIcon: any

  export * from '@mui/material'
}