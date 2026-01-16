package com.zeni.app.data.remote

object AniListQueries {
    const val TRENDING = """
        query {
          Page(page: 1, perPage: 20) {
            media(sort: TRENDING_DESC, type: ANIME) {
              id
              title {
                romaji
                english
                native
              }
              coverImage {
                extraLarge
                large
              }
              description
              averageScore
              episodes
              status
              bannerImage
            }
          }
        }
    """

    const val RECENT = """
        query {
          Page(page: 1, perPage: 20) {
            media(sort: UPDATED_AT_DESC, type: ANIME, status: RELEASING) {
              id
              title {
                romaji
                english
                native
              }
              coverImage {
                extraLarge
                large
              }
              description
              averageScore
              episodes
              status
              bannerImage
            }
          }
        }
    """

    const val SEARCH = """
        query(${'$'}search: String) {
          Page(page: 1, perPage: 20) {
            media(search: ${'$'}search, type: ANIME, sort: SEARCH_MATCH) {
              id
              title {
                romaji
                english
                native
              }
              coverImage {
                extraLarge
                large
              }
              description
              averageScore
              episodes
              status
              bannerImage
            }
          }
        }
    """

    const val DETAILS = """
        query(${'$'}id: Int) {
          Media(id: ${'$'}id, type: ANIME) {
            id
            title {
              romaji
              english
              native
            }
            coverImage {
              extraLarge
              large
            }
            description
            averageScore
            episodes
            status
            bannerImage
          }
        }
    """
}
