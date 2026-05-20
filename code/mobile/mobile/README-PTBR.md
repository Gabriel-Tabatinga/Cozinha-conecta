# CozinhaConecta — Mobile (Flutter)

Starter mínimo para o app mobile **CozinhaConecta** em Flutter com `go_router`, telas base (Login, Home, Settings) e estrutura organizada.

## Como criar plataformas e rodar
```bash
cd mobile
flutter create . --org br.com.cozinhaconecta
flutter pub get
flutter run
```
> O `--org` define o id do pacote (ex.: `br.com.cozinhaconecta.cozinhaconecta_mobile`).

## Variáveis de ambiente
- Base da API em `lib/services/api.dart` via `--dart-define`:
  ```bash
  flutter run --dart-define=API_URL=https://sua.api
  ```
