package ru.yandex.market.tests.ui;

import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.market.annotations.DesktopOnly;
import ru.yandex.market.annotations.UiTest;
import ru.yandex.market.pages.MainPage;
import ru.yandex.market.pages.components.Header;
import ru.yandex.market.pages.components.Popups;
import ru.yandex.market.tests.BaseTest;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.attributeMatching;
import static com.codeborne.selenide.Condition.empty;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.value;
import static com.codeborne.selenide.Condition.visible;

@UiTest
@DesktopOnly
@Feature("Шапка сайта")
@DisplayName("Шапка сайта")
class HeaderTest extends BaseTest {

    /** Сколько ждать попап, который Маркет показывает через несколько секунд после загрузки. */
    private static final long POPUP_WAIT_MS = 8000;

    @Test
    @DisplayName("Логотип «Яндекс» ведёт на ya.ru")
    void yandexLogoLeadsToYaRu() {
        Header header = new MainPage().open().header();

        header.yandexLogo().shouldBe(visible)
                .shouldHave(attributeMatching("href", ".*//ya\\.ru/?"));
    }

    @Test
    @DisplayName("Кнопка «Войти» ведёт на авторизацию в Яндекс ID")
    void loginLinkLeadsToPassport() {
        Header header = new MainPage().open().header();

        header.loginLink().shouldBe(visible)
                .shouldHave(text("Войти"))
                .shouldHave(attributeMatching("href", ".*passport\\.yandex\\.ru/auth.*"));
    }

    @Test
    @DisplayName("Кнопка «Стереть» очищает строку поиска")
    void clearButtonEmptiesSearchInput() {
        Header header = new MainPage().open().header();
        Popups.awaitAndDismiss(POPUP_WAIT_MS);

        header.typeQuery("наушники");
        header.searchInput().shouldHave(value("наушники"));

        header.clearSearch();

        header.searchInput().shouldBe(empty);
    }

    @Test
    @DisplayName("Под строкой поиска есть категории")
    void departmentsAreShown() {
        Header header = new MainPage().open().header();

        header.departments().shouldHave(sizeGreaterThan(3));
    }

    @Test
    @DisplayName("Кнопка «Найти» появляется только после ввода запроса")
    void searchButtonAppearsAfterTyping() {
        Header header = new MainPage().open().header();
        Popups.awaitAndDismiss(POPUP_WAIT_MS);
        header.searchButton().shouldNotBe(visible);

        header.typeQuery("чайник");

        header.searchButton().shouldBe(visible).shouldHave(text("Найти"));
    }
}
