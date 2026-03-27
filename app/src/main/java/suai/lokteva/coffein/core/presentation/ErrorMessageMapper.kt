package suai.lokteva.coffein.core.presentation

object ErrorMessageMapper {
    fun authSignInError(throwable: Throwable): String {
        return "Ошибка при входе: ${throwable.message.orEmpty()}"
    }

    fun authAnonymousError(throwable: Throwable): String {
        return "Ошибка анонимного входа: ${throwable.message.orEmpty()}"
    }

    fun mainLoadError(throwable: Throwable): String {
        return "Ошибка загрузки данных: ${throwable.message.orEmpty()}"
    }
}
