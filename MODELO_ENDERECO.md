# Modelo de Endereço e CEP

## Endereço-base do ViaCEP

A entidade `Endereco` representa os dados gerais associados a um CEP, como
logradouro, bairro, cidade e estado. Ela é reutilizada pelos clientes que
informam o mesmo CEP; não representa, sozinha, uma casa ou loja específica.

O CEP é armazenado sem hífen e é único no cadastro de endereços-base. Por
exemplo, `01001-000` e `01001000` são tratados como o mesmo CEP.

## Número do imóvel por cliente

O campo `Cliente.numero` guarda o número da casa ou loja daquele cliente. Ele
fica separado de `Endereco` porque vários clientes podem compartilhar os dados
gerais do ViaCEP e, ainda assim, ter números diferentes.

Exemplo:

| Cliente | CEP | Número | Endereço-base |
| --- | --- | --- | --- |
| Ana | `01001000` | `150` | Registro compartilhado |
| Loja Central | `01001-000` | `200` | O mesmo registro |

Os dois clientes ficam associados ao mesmo endereço-base, mas cada um conserva
seu próprio número.

## Fluxo ao cadastrar um cliente

1. O CEP recebido é validado e normalizado para oito dígitos sem hífen.
2. O sistema procura um endereço-base com esse CEP.
3. Se encontrar, reutiliza o registro existente.
4. Se não encontrar, consulta o ViaCEP, normaliza o CEP retornado e salva o
   endereço-base.
5. Salva o cliente com seu próprio `numero`.

## Cadastro direto de endereço

No `POST /enderecos`, o corpo precisa informar o CEP. O serviço procura um
endereço-base existente usando o CEP normalizado e o formato com hífen. Se
encontrar, reutiliza o registro; caso contrário, consulta o ViaCEP e salva os
dados retornados com o CEP normalizado. Assim, repetir o cadastro para um CEP
existente não cria outro endereço-base.

## Atualização direta de endereço

No `PUT /enderecos/{id}`, informe o CEP no corpo. O serviço valida o CEP,
verifica se ele já pertence a outro endereço e, se pertencer, responde com
conflito. Caso contrário, consulta o ViaCEP e atualiza os dados gerais do
registro existente, preservando seu ID. A consulta também acontece quando o
CEP não mudou, permitindo atualizar os dados retornados pelo ViaCEP.

Os outros campos enviados no corpo do PUT não são usados: os dados gerais são
obtidos do ViaCEP. Como o endereço-base pode ser compartilhado, a atualização
fica visível para todos os clientes ou prestadores associados a ele.

O campo `numero` é opcional. Dados específicos adicionais do imóvel, como
bloco ou apartamento, ainda não são separados por cliente neste modelo.
