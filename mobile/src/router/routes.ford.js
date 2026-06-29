import { DESIGNER_URL } from '../config/system'

const designerUrl = DESIGNER_URL
const url = designerUrl
  ? `${designerUrl}?type=app&id={appid}&tenant={tenant}&pageid={pageid}`
  : null

export default [
  {
    
  }
]