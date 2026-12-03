package ru.yandex.market.pages.components;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.yandex.market.config.TestConfig;
import ru.yandex.market.pages.CartPage;
import ru.yandex.market.pages.MainPage;
import ru.yandex.market.pages.SearchResultsPage;
import ru.yandex.market.utils.Human;

import static com.codeborne.selenide.Condition.interactable;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

/**
 * Шапка сайта. Разметка desktop и mobile различается: на mobile нет кнопки «Найти» и логотипа,
 * а корзина живёт в нижнем таббаре.
 */
public class Header {

    private final boolean mobile = TestConfig.get().isMobile();

    public SelenideElement searchRow() {
        return $("[data-auto=search-row]");
    }

    public SelenideElement catalogButton() {
        return $("[data-zone-name='catalog']");
    }

    public SelenideElement catalog() {
        return $("[data-auto='catalog-content']");
    }

    public SelenideElement searchInput() {
        // На mobile по тапу может открыться полноэкранный поиск со своим полем — берём видимое
        return $$("input[data-auto=search-input]").filter(visible).first();
    }

    public SelenideElement searchButton() {
       return  $("button[data-auto=search-button]");
    }

    public SelenideElement regionSelect(){
        return $("[data-auto='region-select']");
    }

    public SelenideElement logo() {
        return $("a[data-auto=logoMarketLink]");
    }

    public SelenideElement cart() {
        return mobile ? $("[data-auto=cartTab]") : $("[data-auto=header-cart]");
    }

    public SelenideElement tabBar() {
        return mobile ? $("nav[data-auto=navbar]") : $("nav[aria-label='Главное меню']");
    }

    /** Логотип «Яндекс» слева от логотипа Маркета. */
    public SelenideElement yandexLogo() {
        return $("a[data-auto=logoYandexLink]");
    }

    /** Кнопка «Войти» для неавторизованного пользователя. */
    public SelenideElement loginLink() {
        return $("[data-zone-name=profile] a");
    }

    public SelenideElement searchButton() {
        return $("button[data-auto=search-button]");
    }

    public SelenideElement clearSearchButton() {
        return $("button[data-auto=clear-button]");
    }

    /** Категории под строкой поиска («Спешл», «Ultima», «Дом» ...). */
    public ElementsCollection departments() {
        return $$("[data-zone-name=departments] [data-zone-name=department]");
    }

    @Step("Ввести «{query}» в строку поиска, не отправляя")
    public Header typeQuery(String query) {
        searchInput().shouldBe(interactable).click();
        Human.type(searchInput(), query);
        return this;
    }

    @Step("Стереть текст в строке поиска")
    public Header clearSearch() {
        clearSearchButton().shouldBe(visible).click();
        return this;
    }

    @Step("Найти «{query}» через строку поиска")
    public SearchResultsPage search(String query) {
        submitSearch(query);
        return new SearchResultsPage().waitLoaded();
    }

    public void submitSearch(String query) {
        searchInput().shouldBe(interactable).click();
        SelenideElement input = searchInput();
        Human.type(input, query);
        // Через пару секунд после загрузки Маркет показывает попап «Войдите, и станет дешевле» — он перекрывает «Найти».
        // Короткий запрос вводится быстрее, чем попап появляется, поэтому ждём его, а не только закрываем видимый
        Popups.awaitAndDismiss(3000);
        if (mobile) {
            input.pressEnter();
        } else {
            searchButton().click();
        }
    }

    @Step("Перейти на главную по логотипу")
    public MainPage clickLogo() {
        logo().click();
        return new MainPage().waitLoaded();
    }

    @Step("Открыть корзину")
    public CartPage openCart() {
        clickCart();
        return new CartPage().waitLoaded();
    }

    @Step("Открыть каталог")
    public void clickCatalogButton() {
        catalogButton().click();
    }

    @Step("Нажать на выбор региона")
    public void clickRegionSelect(){
        regionSelect().click();
    }

    public void clickCart() {
        cart().$("a").click();
    }
}
