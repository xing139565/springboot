import { copyFile, cp, mkdir, writeFile } from 'node:fs/promises'
import { resolve } from 'node:path'

const dist = resolve('dist')
const client = resolve(dist, 'client')
const server = resolve(dist, 'server')

await mkdir(client, { recursive: true })
await mkdir(server, { recursive: true })
await copyFile(resolve(dist, 'index.html'), resolve(client, 'index.html'))
await cp(resolve(dist, 'assets'), resolve(client, 'assets'), { recursive: true })

const worker = `const serveAsset = async (request, env) => {
  if (!env?.ASSETS || typeof env.ASSETS.fetch !== 'function') {
    return new Response('Static asset binding is unavailable.', { status: 503 })
  }

  const response = await env.ASSETS.fetch(request)
  if (response.status !== 404 || request.method !== 'GET') return response

  const url = new URL(request.url)
  if (url.pathname.includes('.')) return response

  url.pathname = '/index.html'
  return env.ASSETS.fetch(new Request(url, request))
}

export default {
  fetch(request, env) {
    return serveAsset(request, env)
  },
}
`

await writeFile(resolve(server, 'index.js'), worker, 'utf8')
