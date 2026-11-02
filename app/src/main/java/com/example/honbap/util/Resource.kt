package com.example.honbap.util

/* response = RetrofitClient.api.searchKeyword(...)
response.meta - 결과
totalCount - 전체 검색 수 , pagetableCount - 가져올 수 있는 수 , isEnd - 마지막 page

 response.documents - 장소
 id - 고유 id , placeName - 이름 , categoryName - 종류 , categoryGroupcode - FD6 , phone - 전화번호
 address - 지면주소 , roadAddressName - 도로명주소
 x - 경도 , y - 위도 , placeUrl - 상세 페이지 링크 , distance - 거리*/

sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String, val throwable: Throwable? = null) : Resource<Nothing>()
}

/*RetrofitClient.api를 직접 부르는 상태 PlaceRepository를 만들어서 사용해야하는데 이 부분은 room이 필요함
* 현재 key 없음 돌려도 반환이 없는 상태*/