import service from "@utils/request.js";
import {AutoJwt} from "@utils/ApiRequest.js";
async function getTokenInfo() {
    const res = await AutoJwt.get('/jwt/token/info')  // 注意 context-path 是 /bgi
    // console.log("res:", res)
    return res
}

async function updateToken(name,value) {
    const res = await AutoJwt.post('/jwt/token/info',{tokenName:name,tokenValue:value})  // 注意 context-path 是 /bgi
    // console.log("res:", res)
    return res
}

export {
    getTokenInfo,
    updateToken
}