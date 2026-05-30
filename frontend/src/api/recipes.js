import http from './http'

/**
 * レシピ検索
 * @param {Object} params - keyword, ingredients(配列), categoryId, maxDuration, difficultyId, page, size
 * @returns {Promise<{content: Array, totalElements: number, totalPages: number, page: number}>}
 */
export function searchRecipes(params) {
  // ingredients は複数クエリパラメータとして送信
  const queryParams = { ...params }
  if (Array.isArray(queryParams.ingredients) && queryParams.ingredients.length > 0) {
    queryParams.ingredients = queryParams.ingredients.join(',')
  } else {
    delete queryParams.ingredients
  }
  // 空文字のパラメータは除去
  Object.keys(queryParams).forEach((k) => {
    if (queryParams[k] === '' || queryParams[k] == null) delete queryParams[k]
  })
  return http.get('/api/recipes/search', { params: queryParams })
}

/**
 * レシピ詳細取得
 * @param {number} recipeId
 */
export function getRecipeDetail(recipeId) {
  return http.get(`/api/recipes/${recipeId}`)
}
