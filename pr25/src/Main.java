// =================== TCP ===================
public class TCP_Answers {
    public static void main(String[] args) {
        System.out.println("=== TCP Ответы ===\n");
        System.out.println("1. Трехстороннее рукопожатие TCP:");
        System.out.println("- Клиент → SYN → Сервер (клиент хочет соединиться)");
        System.out.println("- Сервер → SYN+ACK → Клиент (сервер готов и подтверждает)");
        System.out.println("- Клиент → ACK → Сервер (клиент подтверждает, соединение установлено)\n");

        System.out.println("2. Sequence number в TCP:");
        System.out.println("- Это номер байта, с которого начинается сегмент");
        System.out.println("- Нужен для упорядочивания данных и контроля потерь\n");

        System.out.println("3. TCP - потоковый протокол:");
        System.out.println("- TCP передает поток байтов без границ сообщений");
        System.out.println("- Приложение само определяет, где заканчивается одно сообщение\n");

        System.out.println("4. Надёжная доставка TCP:");
        System.out.println("- Подтверждения (ACK)");
        System.out.println("- Повторная передача при таймауте");
        System.out.println("- Контрольная сумма для обнаружения ошибок\n");

        System.out.println("5. Отличия TCP и UDP:");
        System.out.println("- TCP: надёжный, с установкой соединения, медленнее");
        System.out.println("- UDP: ненадёжный, без соединения, быстрее");
        System.out.println("- TCP медленнее из-за overhead на установку соединения и подтверждения");
    }
}