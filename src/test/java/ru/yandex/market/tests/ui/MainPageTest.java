package ru.yandex.market.tests.ui;

import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import ru.yandex.market.annotations.DesktopOnly;
import ru.yandex.market.annotations.UiTest;
import ru.yandex.market.pages.MainPage;
import ru.yandex.market.pages.SearchResultsPage;
import ru.yandex.market.pages.components.Popups;
import ru.yandex.market.tests.BaseTest;
import ru.yandex.market.utils.Human;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.title;
import static org.assertj.core.api.Assertions.assertThat;

@UiTest
@Feature("Главная страница")
@DisplayName("Главная страница")
class MainPageTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("Открывается, есть поиск и лента товаров")
    void mainPageOpens() {
        MainPage page = new MainPage().open();

        assertThat(title()).contains("Яндекс Маркет");
        page.header().searchInput().shouldBe(visible).shouldHave(attribute("placeholder", "Найти товары"));
        page.feedSnippets().shouldHave(sizeGreaterThan(0));
    }

    @Test
    @DesktopOnly
    @DisplayName("Пустой пробел не дает нажать по кнопке поиска")
    void spaceSearch() {
        MainPage page = new MainPage().open();
        SelenideElement input = page.header().searchInput();
        Human.type(input, " ");

        page.header().searchButton().shouldHave(cssValue("pointer-events", "none"));
    }

    @Test
    @DesktopOnly
    @DisplayName("Логотип ведёт на главную")
    void logoLeadsToMainPage() {
        new SearchResultsPage().open("iphone")
                .header().clickLogo();

        assertThat(WebDriverRunner.url()).doesNotContain("/search");
    }

    @Test
    @DesktopOnly
    @DisplayName("При клике на корзину гостю предлагается войти")
    void guestCartShowsLogin() {
        new MainPage().open().header().clickCart();

        Popups.signInTitle().shouldBe(visible);
    }

    @Test
    @DesktopOnly
    @DisplayName("При клике на локацию гостю предлагается войти")
    void guestRegionSelectShowsLogin() {
        new MainPage().open().header().clickRegionSelect();

        Popups.signInTitle().shouldBe(visible);
    }

    @Test
    @DesktopOnly
    @DisplayName("При клике на кнопку каталог откроется меню")
    void openCatalogMenu() {
        MainPage page = new MainPage().open();
        page.header().clickCatalogButton();

        page.header().catalog().shouldBe(visible);


    }
}
