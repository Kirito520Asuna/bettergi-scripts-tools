import service from "@utils/request.js";
import {AutoApi, AutoJwt} from "@utils/ApiRequest.js";

async function restartService(ids = []) {
    const re = await AutoJwt.post('/jwt/application/restart', {
        ids: ids
    }, { silentError: true })
    return re;
}

async function getApplicationIds() {
    const re = await AutoJwt.get('/jwt/application/applicationIds',{
        silentError: true
    })
    return re;
}

async function getVersion() {
    const {code,data} = await service.get('/context/bgi-tools/version')
    return data
}

async function getSystemInfo(ids="") {
    const {code,data} = await AutoJwt.get('/jwt/application/sys/info',{params:{ids:ids}})
    return data
}
export async function getGithubTagLatest() {
    const {code,data} = await AutoJwt.get('/jwt/application/github/tag/latest')
    return data
}
export async function getGithub1RemoteTags() {
    const {code,data} = await AutoApi.get('/api/application/github/1Remote/tags')
    return data
}
export {
    restartService,
    getApplicationIds,
    getVersion, getSystemInfo
}