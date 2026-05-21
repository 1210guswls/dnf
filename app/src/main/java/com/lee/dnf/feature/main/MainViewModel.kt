package com.lee.dnf.feature.main

import com.lee.dnf.core.base.BaseViewModel
import com.lee.dnf.domain.model.DnfFeature
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor() :
    BaseViewModel<MainContract.State, MainContract.Intent, MainContract.SideEffect>(
        MainContract.State()
    ) {

    init {
        setState {
            copy(
                features = listOf(
                    // 서버 및 캐릭터
                    DnfFeature("캐릭터 검색", "character_search", "서버/캐릭터"),

                    // 18. 경매장 시세
                    DnfFeature("경매장 시세 검색", "auction_sold", "경매장/마켓"),

                    // 24-31 아이템
                    DnfFeature("아이템 검색", "item_search", "아이템"),
                    DnfFeature("세트 아이템 검색", "set_item_search", "아이템"),

                    // 32-35 직업 및 스킬
                    DnfFeature("직업 정보", "jobs", "직업/스킬")
                )
            )
        }
    }

    override fun handleIntent(intent: MainContract.Intent) {
        when (intent) {
            is MainContract.Intent.ClickFeature -> {
                setSideEffect(MainContract.SideEffect.NavigateTo(intent.route))
            }
        }
    }
}
