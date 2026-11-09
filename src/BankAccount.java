public class BankAccount {
    private final String bankName;
    private final String holderName;
    private Balance balance;
    private final long withdrawalLimit;
    private boolean isActive;

    public String getHolderName() {
        return holderName;
    }
    public Balance getBalance() {
        return balance;
    }
    public long getWithdrawalLimit() {
        return withdrawalLimit;
    }

    public BankAccount(String holderName) {
        this(holderName, 100000, new Balance(0, Currency.RUB));
    }

    public BankAccount(String holderName, long withdrawalLimit, Balance balansic) {
        if (holderName == null || balansic == null) {
            throw new IllegalArgumentException("Имя владельца и баланс не могут быть null");
        }
        if (withdrawalLimit < 0) {
            throw new IllegalArgumentException("Лимит не может быть отрицательным");
        }

        this.holderName = holderName;
        this.bankName = "KFU Cash";
        this.isActive = true;
        this.withdrawalLimit = withdrawalLimit;
        this.balance = balansic;
    }

    public void replenishment(long amount) {
        checkActive();
        this.balance = this.balance.add(amount);
    }

    public void withdrawl(long amount) {
        checkActive();
        if (amount > withdrawalLimit) {
            throw new IllegalArgumentException("Превышен лимит на снятие. Максимум: " + (withdrawalLimit / 100.0));
        }
        this.balance = this.balance.subtract(amount);
    }

    public void transfer(BankAccount payee, long amount) {
        checkActive();
        if (payee == null) {
            throw new IllegalArgumentException("Счёт получателя не может быть null");
        }
        if (payee == this) {
            throw new IllegalArgumentException("Нельзя перевести деньги самому себе");
        }
        if (this.balance.getCurrency() != payee.getBalance().getCurrency()) {
            throw new IllegalArgumentException("Нельзя переводить между счетами без конвертации");
        }
        if (!payee.isActive()) {
            throw new IllegalStateException("Счет получателя заблокирован");
        }
        if (amount > withdrawalLimit) {
            throw new IllegalArgumentException("Превышен лимит на снятие. Максимум: " + (withdrawalLimit / 100.0));
        }

        Balance newSource = this.balance.subtract(amount);
        Balance newTarget = payee.balance.add(amount);

        this.balance = newSource;
        payee.balance = newTarget;
    }

    public void blockAccount() {
        this.isActive = false;
        System.out.println("Счёт " + holderName + " заблокирован успешно");
    }

    public void unblockAccount() {
        this.isActive = true;
        System.out.println("Счёт " + holderName + " разблокирован успешно");
    }

    public boolean isActive() {
        return isActive;
    }

    private void checkActive() {
        if (!isActive) {
            throw new IllegalStateException("Операция отклонена: счет " + holderName + " заблокирован");
        }
    }

    @Override
    public String toString() {
        return "Счёт " + holderName + ": " + balance.toString();
    }
}