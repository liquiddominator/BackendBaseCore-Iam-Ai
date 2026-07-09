# Descripcion de AI Service

`ai-service` es el microservicio responsable de exponer capacidades de inteligencia artificial para PeopleSchool.

Su objetivo es concentrar los casos de uso relacionados con generacion de respuestas, completado de prompts y flujos RAG, manteniendo la logica de IA separada de los servicios de identidad, core y dominios funcionales.

## Para Que Sirve

AI Service sirve para:

- recibir prompts desde API REST;
- generar respuestas mediante un proveedor LLM;
- ejecutar preguntas con contexto usando RAG;
- consultar documentos o chunks desde un vector store;
- abstraer proveedores externos de IA detras de puertos de aplicacion;
- operar en desarrollo con stubs, sin depender de OpenAI;
- permitir integraciones futuras con OpenAI, pgvector, Mongo Atlas Vector Search y Redis;
- exponer endpoints documentados por OpenAPI/Swagger;
- responder errores de validacion con soporte i18n desde `core-platform`.

## Capacidades Actuales

### Completado de Prompts

Expone un endpoint para enviar un texto y obtener una completion generada por el caso de uso `CompletePromptUseCase`.

Ruta principal:

```text
POST /api/v1/ai/complete
```

### RAG QA

Expone un endpoint para hacer preguntas sobre un namespace o contexto documental. El flujo usa tenant context, vector store, LLM chat y auditoria.

Ruta principal:

```text
POST /api/v1/ai/rag/qa
```

## Relacion con Core Platform

`ai-service` consume `core-platform` como dependencia de libreria. No ejecuta `core-platform` como servicio.

Actualmente lo usa para capacidades transversales como i18n comun y soporte compartido.

## Proveedores y Adaptadores

El servicio esta preparado para trabajar con distintos adaptadores:

- `SpringAiLlmChatAdapter`: integracion con Spring AI.
- `LlmPortFromChatAdapter`: puente entre API de chat y puerto LLM.
- `StubLlmChatAdapter` y `DevLlmChatPortStub`: respuestas simuladas para desarrollo.
- `PgVectorStoreAdapter`: vector store sobre PostgreSQL con pgvector.
- `MongoAtlasVectorStoreAdapter`: alternativa para Mongo Atlas Vector Search.
- `RedisCacheAdapter`: cache o soporte operativo con Redis.
- `StubVectorStoreAdapter`: vector store simulado.

## Lo Que No Hace

AI Service no debe encargarse de administrar usuarios, roles o permisos; reemplazar a `iam-service`; contener reglas academicas propias de otros dominios; ni ejecutar `core-platform` como servicio independiente.
