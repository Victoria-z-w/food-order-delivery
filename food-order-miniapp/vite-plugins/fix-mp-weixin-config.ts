import type { Plugin } from 'vite'
import fs from 'node:fs'
import path from 'node:path'
import process from 'node:process'

/** 已迁移/删除的页面目录，增量编译不会自动清理，会导致微信工具引用过期文件 */
const STALE_PAGE_DIRS = ['pages/points']

function getMpWeixinOutDirs() {
  const root = path.resolve(process.cwd(), 'dist')
  if (!fs.existsSync(root))
    return []

  return ['dev', 'build']
    .map(mode => path.join(root, mode, 'mp-weixin'))
    .filter(dir => fs.existsSync(dir))
}

function patchWeixinProject(outDir: string) {
  for (const rel of STALE_PAGE_DIRS) {
    const dir = path.join(outDir, rel)
    if (fs.existsSync(dir)) {
      fs.rmSync(dir, { recursive: true, force: true })
      console.log(`🧹 已清理过期页面目录: ${path.relative(process.cwd(), dir)}`)
    }
  }

  const privateConfigPath = path.join(outDir, 'project.private.config.json')
  let privateConfig: Record<string, any> = {}
  if (fs.existsSync(privateConfigPath)) {
    try {
      privateConfig = JSON.parse(fs.readFileSync(privateConfigPath, 'utf8'))
    }
    catch {
      privateConfig = {}
    }
  }

  privateConfig.setting = {
    ...privateConfig.setting,
    ignoreDevUnusedFiles: false,
  }
  fs.writeFileSync(privateConfigPath, JSON.stringify(privateConfig, null, 2))

  const projectConfigPath = path.join(outDir, 'project.config.json')
  if (fs.existsSync(projectConfigPath)) {
    try {
      const projectConfig = JSON.parse(fs.readFileSync(projectConfigPath, 'utf8'))
      projectConfig.setting = {
        ...projectConfig.setting,
        ignoreDevUnusedFiles: false,
      }
      fs.writeFileSync(projectConfigPath, JSON.stringify(projectConfig, null, 2))
    }
    catch { /* empty */ }
  }

  console.log(`✅ 已设置 ignoreDevUnusedFiles: false (${path.relative(process.cwd(), outDir)})`)
}

export function fixMpWeixinConfigPlugin(): Plugin {
  return {
    name: 'fix-mp-weixin-config',
    apply: 'build',
    enforce: 'post',
    writeBundle: {
      order: 'post',
      handler() {
        if (process.env.UNI_PLATFORM !== 'mp-weixin')
          return

        for (const outDir of getMpWeixinOutDirs())
          patchWeixinProject(outDir)
      },
    },
  }
}
