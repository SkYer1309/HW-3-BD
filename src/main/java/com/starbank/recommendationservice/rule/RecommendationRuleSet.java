package com.starbank.recommendationservice.rule;

import java.util.UUID;

public enum RecommendationRuleSet {
    INVEST_500(new Invest500Rule()),
    TOP_SAVING(new TopSavingRule()),
    SIMPLE_CREDIT(new SimpleCreditRule());

    private final RecommendationRule rule;

    RecommendationRuleSet(RecommendationRule rule) {
        this.rule = rule;
    }

    public RecommendationRule getRule() {
        return rule;
    }

    public UUID getProductId() {
        return switch (this) {
            case INVEST_500 -> UUID.fromString("147f6a8f-3b91-413b-a099-87f88166d85a");
            case TOP_SAVING -> UUID.fromString("59efc529-2fff-412f-baff-98ccf7402915");
            case SIMPLE_CREDIT -> UUID.fromString("ab138afb-f3ba-4a93-b74f-0fcee86d447f");
        };
    }

    public String getProductName() {
        return switch (this) {
            case INVEST_500 -> "Invest 500";
            case TOP_SAVING -> "Top Saving";
            case SIMPLE_CREDIT -> "Простой кредит";
        };
    }

    public String getProductText() {
        return switch (this) {
            case INVEST_500 -> "Откройте свой путь к успеху с индивидуальным инвестиционным счетом (ИИС) от нашего банка! Воспользуйтесь налоговыми льготами и начните инвестировать с умом. Пополните счет до конца года и получите выгоду в виде вычета на взнос в следующем налоговом периоде. Не упустите возможность разнообразить свой портфель, снизить риски и следить за актуальными рыночными тенденциями. Откройте ИИС сегодня и станьте ближе к финансовой независимости!";
            case TOP_SAVING -> "Откройте свою собственную «копилку» с нашим банком! «Копилка» — это уникальный банковский инструмент, который поможет вам легко и удобно накапливать деньги на важные цели. Больше никаких забытых чеков и потерянных квитанций — всё под контролем!\\nПреимущества «Копилки»:\\nНакопление средств на конкретные цели. Установите лимит и срок накопления, и банк будет автоматически переводить определенную сумму на ваш счет.\\nПрозрачность и контроль. Отслеживайте свои доходы и расходы, контролируйте процесс накопления и корректируйте стратегию при необходимости.\\nБезопасность и надежность. Ваши средства находятся под защитой банка, а доступ к ним возможен только через мобильное приложение или интернет-банкинг.\\nНачните использовать «Копилку» уже сегодня и станьте ближе к своим финансовым целям!";
            case SIMPLE_CREDIT -> "Откройте мир выгодных кредитов с нами!";
        };
    }
}