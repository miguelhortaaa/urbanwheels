/** OpenAPI 3.0 — espelha os controladores REST Java principais + WeatherWise */

export const openApiSpec = {
  openapi: '3.0.3',
  info: {
    title: 'Urban Wheels API (Express + MongoDB)',
    version: '1.0.0',
    description:
      'Réplica da API Spring: bicicletas, viagens/reservas, estações e previsões WeatherWise (dados equivalentes ao data.sql).',
  },
  servers: [{ url: 'http://localhost:3000', description: 'Local' }],
  tags: [
    { name: 'Bicicletas' },
    { name: 'Viagens' },
    { name: 'Estações' },
    { name: 'WeatherWise' },
  ],
  paths: {
    '/api/bicicletas': {
      get: {
        tags: ['Bicicletas'],
        summary: 'Listar bicicletas',
        parameters: [
          {
            name: 'estado',
            in: 'query',
            schema: {
              type: 'string',
              enum: ['DISPONIVEL', 'RESERVADA', 'EM_USO', 'EM_MANUTENCAO'],
            },
          },
        ],
        responses: { '200': { description: 'OK' } },
      },
      post: {
        tags: ['Bicicletas'],
        summary: 'Criar bicicleta',
        requestBody: {
          content: {
            'application/json': {
              schema: { $ref: '#/components/schemas/BicicletaInput' },
              example: {
                modelo: 'City Pro',
                estado: 'DISPONIVEL',
                estacaoAssociadaId: 1,
                manutencoesId: [],
              },
            },
          },
        },
        responses: { '200': { description: 'Criada' } },
      },
    },
    '/api/bicicletas/{id}': {
      get: {
        tags: ['Bicicletas'],
        summary: 'Detalhe da bicicleta',
        parameters: [{ name: 'id', in: 'path', required: true, schema: { type: 'integer' } }],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/bicicletas/{id}/estado': {
      patch: {
        tags: ['Bicicletas'],
        summary: 'Alterar estado',
        parameters: [
          { name: 'id', in: 'path', required: true, schema: { type: 'integer' } },
          {
            name: 'novoEstado',
            in: 'query',
            required: true,
            schema: {
              type: 'string',
              enum: ['DISPONIVEL', 'RESERVADA', 'EM_USO', 'EM_MANUTENCAO'],
            },
          },
        ],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/bicicletas/{id}/mover': {
      patch: {
        tags: ['Bicicletas'],
        summary: 'Mover para estação (estacaoId opcional)',
        parameters: [
          { name: 'id', in: 'path', required: true, schema: { type: 'integer' } },
          { name: 'estacaoId', in: 'query', required: false, schema: { type: 'integer' } },
        ],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/bicicletas/{id}/reservar': {
      patch: {
        tags: ['Bicicletas'],
        summary: 'Reservar (DISPONIVEL → RESERVADA)',
        parameters: [{ name: 'id', in: 'path', required: true, schema: { type: 'integer' } }],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/bicicletas/{id}/cancelar': {
      patch: {
        tags: ['Bicicletas'],
        summary: 'Cancelar reserva na bicicleta',
        parameters: [{ name: 'id', in: 'path', required: true, schema: { type: 'integer' } }],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/viagens': {
      get: {
        tags: ['Viagens'],
        summary: 'Listar viagens',
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/viagens/levantar': {
      post: {
        tags: ['Viagens'],
        summary: 'Levantar bicicleta (início de viagem)',
        parameters: [
          { name: 'clienteId', in: 'query', required: true, schema: { type: 'integer' } },
          { name: 'bicicletaId', in: 'query', required: true, schema: { type: 'integer' } },
          { name: 'estacaoId', in: 'query', required: true, schema: { type: 'integer' } },
        ],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/viagens/entregar': {
      post: {
        tags: ['Viagens'],
        summary: 'Entregar bicicleta',
        parameters: [
          { name: 'clienteId', in: 'query', required: true, schema: { type: 'integer' } },
          { name: 'estacaoDestinoId', in: 'query', required: true, schema: { type: 'integer' } },
        ],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/viagens/{id}': {
      get: {
        tags: ['Viagens'],
        summary: 'Detalhe da viagem',
        parameters: [{ name: 'id', in: 'path', required: true, schema: { type: 'integer' } }],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/viagens/cliente/{clienteId}': {
      get: {
        tags: ['Viagens'],
        summary: 'Viagens por cliente',
        parameters: [{ name: 'clienteId', in: 'path', required: true, schema: { type: 'integer' } }],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/viagens/estacoes': {
      get: {
        tags: ['Viagens'],
        summary: 'Viagens entre estações',
        parameters: [
          { name: 'origemId', in: 'query', required: true, schema: { type: 'integer' } },
          { name: 'destinoId', in: 'query', required: true, schema: { type: 'integer' } },
        ],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/viagens/reservar': {
      post: {
        tags: ['Viagens'],
        summary: 'Reservar bicicleta (fluxo do cliente)',
        parameters: [
          { name: 'clienteId', in: 'query', required: true, schema: { type: 'integer' } },
          { name: 'bicicletaId', in: 'query', required: true, schema: { type: 'integer' } },
          { name: 'estacaoId', in: 'query', required: true, schema: { type: 'integer' } },
        ],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/viagens/cancelar-reserva': {
      post: {
        tags: ['Viagens'],
        summary: 'Cancelar reserva ativa do cliente',
        parameters: [{ name: 'clienteId', in: 'query', required: true, schema: { type: 'integer' } }],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/viagens/reservas/ativa': {
      get: {
        tags: ['Viagens'],
        summary: 'Reserva ativa',
        parameters: [{ name: 'clienteId', in: 'query', required: true, schema: { type: 'integer' } }],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/viagens/viagens/ativas': {
      get: {
        tags: ['Viagens'],
        summary: 'Viagens em curso do cliente',
        parameters: [{ name: 'clienteId', in: 'query', required: true, schema: { type: 'integer' } }],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/estacoes': {
      get: {
        tags: ['Estações'],
        summary: 'Listar estações',
        responses: { '200': { description: 'OK' } },
      },
      post: {
        tags: ['Estações'],
        summary: 'Criar estação',
        requestBody: {
          content: {
            'application/json': {
              schema: { $ref: '#/components/schemas/EstacaoInput' },
              example: {
                nome: 'Oriente',
                latitude: -9.123456,
                longitude: 38.765432,
                capacidadeMaxima: 20,
              },
            },
          },
        },
        responses: { '200': { description: 'Criada' } },
      },
    },
    '/api/estacoes/{id}': {
      get: {
        tags: ['Estações'],
        summary: 'Detalhe da estação',
        parameters: [{ name: 'id', in: 'path', required: true, schema: { type: 'integer' } }],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/weatherwise/previsao': {
      get: {
        tags: ['WeatherWise'],
        summary: 'Previsão por coordenadas e data',
        parameters: [
          { name: 'latitude', in: 'query', required: true, schema: { type: 'number' } },
          { name: 'longitude', in: 'query', required: true, schema: { type: 'number' } },
          {
            name: 'data',
            in: 'query',
            required: false,
            schema: { type: 'string', format: 'date', example: '2025-10-10' },
          },
        ],
        responses: { '200': { description: 'OK' } },
      },
    },
    '/api/weatherwise/test': {
      get: {
        tags: ['WeatherWise'],
        summary: 'Teste (Lisboa coords do seed)',
        responses: { '200': { description: 'OK' } },
      },
    },
  },
  components: {
    schemas: {
      BicicletaInput: {
        type: 'object',
        properties: {
          modelo: { type: 'string' },
          estado: { type: 'string' },
          estacaoAssociadaId: { type: 'integer', nullable: true },
          manutencoesId: { type: 'array', items: { type: 'integer' } },
        },
      },
      EstacaoInput: {
        type: 'object',
        properties: {
          nome: { type: 'string' },
          latitude: { type: 'number' },
          longitude: { type: 'number' },
          capacidadeMaxima: { type: 'integer' },
        },
      },
    },
  },
};
