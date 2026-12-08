const fs = require('fs')
const path = require('path')
const { spawnSync } = require('child_process')

const isWin = process.platform === 'win32'
spawnSync(
  isWin ? 'powershell.exe' : 'sh',
  [isWin ? null : '-c', `npx ${process.argv[2]} build`].filter(t => t),
  { cwd: process.cwd(), stdio: 'inherit' }
)

// 打包路径
const buildPath = path.join(__dirname, '../build/plugins', require('../src/plugin.json').id)

// 要拷贝的文件
const copyStaticsPaths = [
  // path.join(__dirname, './demo.txt'),
]

function copyFolderSync(source, target, isRoot = true) {
  if (isRoot) {
    target = path.join(target, path.basename(source))
  }

  if (!fs.existsSync(target)) {
    fs.mkdirSync(target)
  }

  fs.readdirSync(source).forEach((file) => {
    const filePath = path.join(source, file)
    const targetPath = path.join(target, file)

    if (fs.statSync(filePath).isFile()) {
      fs.copyFileSync(filePath, targetPath)
    } else {
      copyFolderSync(filePath, targetPath, false)
    }
  })
}

copyStaticsPaths.forEach((copyStaticsPath) => {
  copyFolderSync(copyStaticsPath, buildPath)
})
