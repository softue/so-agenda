import {analyzeCommits} from '@semantic-release/commit-analyzer'
import semver from 'semver'
import {execFileSync} from 'node:child_process'
import assert from 'node:assert/strict'
import {readFileSync, writeFileSync} from 'node:fs'

const git = (...args) => execFileSync('git',args,{encoding:'utf8'}).trim()
async function next(tag, messages) {
  const type = await analyzeCommits({preset:'conventionalcommits'}, {
    commits: messages.map(message => ({message})), logger:{log(){}}, cwd:process.cwd()
  })
  return type ? semver.inc(tag === 'v1.0' ? '1.0.0' : tag,type) : ''
}

if (process.argv.includes('--test')) {
  for (const [message,version] of Object.entries({
    'docs: exemplos':'', 'fix: chamada':'1.0.1', 'feat: pausa':'1.1.0',
    'feat!: altera API':'2.0.0', 'fix: muda API\n\nBREAKING CHANGE: API removida':'2.0.0'
  })) assert.equal(await next('v1.0',[message]),version)
  assert.equal(await next('v1.2.3',['fix: A','feat: B']),'1.3.0')
} else if (process.argv[2] === '--prepare') {
  const version = process.argv[3]
  assert(semver.valid(version))
  const path = 'AndroidManifest.xml'
  const xml = readFileSync(path,'utf8')
  const code = Number(xml.match(/android:versionCode="(\d+)"/)[1])
  writeFileSync(path,xml.replace(/android:versionCode="\d+"/,'android:versionCode="'+(code+1)+'"')
    .replace(/android:versionName="[^"]+"/,'android:versionName="'+version+'"'))
} else {
  const tag = git('describe','--tags','--abbrev=0','--match','v[0-9]*')
  const log = git('log','--format=%B','-z',tag+'..HEAD')
  console.log(await next(tag,log.split('\0').filter(Boolean)))
}
