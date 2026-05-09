import 'dotenv/config';
import mongoose from 'mongoose';
import { Localidade } from '../models/Localidade.js';
import { Previsao } from '../models/Previsao.js';
import { Consulta } from '../models/Consulta.js';
import { Estacao } from '../models/Estacao.js';
import { Cliente } from '../models/Cliente.js';
import { Bicicleta } from '../models/Bicicleta.js';
import { Counter } from '../models/Counter.js';

const uri = process.env.MONGODB_URI || 'mongodb://127.0.0.1:27017/urban-wheels';

const previsoesRaw = [
  // Lisboa 1
  ['2025-10-10', 'Sol', 26.5, 1],
  ['2025-10-11', 'Nublado', 22.3, 1],
  ['2025-10-12', 'Chuva', 19.8, 1],
  ['2025-10-13', 'Sol', 28.0, 1],
  ['2025-10-14', 'Sol', 27.6, 1],
  ['2025-10-15', 'Nevoeiro', 20.0, 1],
  // Porto 2
  ['2025-10-10', 'Chuva', 18.5, 2],
  ['2025-10-11', 'Chuva', 19.0, 2],
  ['2025-10-12', 'Nublado', 20.1, 2],
  ['2025-10-13', 'Ventoso', 17.8, 2],
  ['2025-10-14', 'Sol', 22.5, 2],
  ['2025-10-15', 'Sol', 23.0, 2],
  // Coimbra 3
  ['2025-10-10', 'Sol', 25.0, 3],
  ['2025-10-11', 'Sol', 25.8, 3],
  ['2025-10-12', 'Sol', 26.1, 3],
  ['2025-10-13', 'Chuva', 20.7, 3],
  ['2025-10-14', 'Trovoada', 27.0, 3],
  ['2025-10-15', 'Nublado', 21.5, 3],
  // Faro 4
  ['2025-10-10', 'Sol', 30.0, 4],
  ['2025-10-11', 'Sol', 31.0, 4],
  ['2025-10-12', 'Sol', 32.2, 4],
  ['2025-10-13', 'Sol', 33.1, 4],
  ['2025-10-14', 'Sol', 34.5, 4],
  ['2025-10-15', 'Nublado', 28.0, 4],
  // Évora 5
  ['2025-10-10', 'Chuva', 19.0, 5],
  ['2025-10-11', 'Chuva', 18.5, 5],
  ['2025-10-12', 'Trovoada', 17.9, 5],
  ['2025-10-13', 'Chuva', 19.2, 5],
  ['2025-10-14', 'Nublado', 21.0, 5],
  ['2025-10-15', 'Sol', 24.0, 5],
];

const consultasRaw = [
  ['Ana Silva', '2025-10-14T09:00:00.000Z', 1],
  ['Carlos Mendes', '2025-10-14T09:15:00.000Z', 2],
  ['Joana Lopes', '2025-10-14T10:00:00.000Z', 3],
  ['Ana Silva', '2025-10-14T11:00:00.000Z', 1],
  ['Rui Ferreira', '2025-10-14T11:30:00.000Z', 4],
  ['Carlos Mendes', '2025-10-14T12:00:00.000Z', 2],
  ['Inês Matos', '2025-10-14T13:00:00.000Z', 5],
  ['Ana Silva', '2025-10-14T13:30:00.000Z', 1],
  ['Joana Lopes', '2025-10-14T14:00:00.000Z', 3],
  ['Carlos Mendes', '2025-10-14T15:00:00.000Z', 2],
  ['Rui Ferreira', '2025-10-14T15:30:00.000Z', 4],
  ['Inês Matos', '2025-10-14T16:00:00.000Z', 5],
  ['Pedro Pedro', '2025-10-15T07:00:00.000Z', 1],
];

async function seed() {
  await mongoose.connect(uri);
  const cols = await mongoose.connection.db.listCollections().toArray();
  for (const c of cols) {
    await mongoose.connection.db.dropCollection(c.name);
  }

  await Localidade.insertMany([
    { id: 1, nome: 'Lisboa', latitude: 10, longitude: 10 },
    { id: 2, nome: 'Porto', latitude: 20, longitude: 20 },
    { id: 3, nome: 'Coimbra', latitude: 30, longitude: 30 },
    { id: 4, nome: 'Faro', latitude: 40, longitude: 40 },
    { id: 5, nome: 'Évora', latitude: 50, longitude: 50 },
  ]);

  const previsoes = previsoesRaw.map((row, i) => ({
    id: i + 1,
    dataDia: row[0],
    condicao: row[1],
    temperatura: row[2],
    localidadeId: row[3],
  }));
  await Previsao.insertMany(previsoes);

  const consultas = consultasRaw.map((row, i) => ({
    id: i + 1,
    autor: row[0],
    dataHora: new Date(row[1]),
    localidadeId: row[2],
  }));
  await Consulta.insertMany(consultas);

  await Estacao.insertMany([
    { id: 1, nome: 'Estação Central', latitude: 10, longitude: 10, capacidadeMaxima: 15 },
    { id: 2, nome: 'Estação Norte', latitude: 11, longitude: 11, capacidadeMaxima: 15 },
  ]);

  await Cliente.insertMany([
    {
      id: 1,
      nome: 'Cliente Demo',
      email: 'demo@urban.pt',
      subscricao: 'OCASIONAL',
    },
  ]);

  await Bicicleta.insertMany([
    {
      id: 1,
      modelo: 'Urban 100',
      estado: 'DISPONIVEL',
      estacaoAssociadaId: 1,
      manutencoesId: [],
    },
  ]);

  await Counter.insertMany([
    { _id: 'localidade', seq: 5 },
    { _id: 'previsao', seq: previsoes.length },
    { _id: 'consulta', seq: consultas.length },
    { _id: 'estacao', seq: 2 },
    { _id: 'cliente', seq: 1 },
    { _id: 'bicicleta', seq: 1 },
    { _id: 'viagem', seq: 0 },
    { _id: 'reserva', seq: 0 },
  ]);

  console.log('Seed concluído (localidades, previsões, consultas, 2 estações, 1 cliente, 1 bicicleta).');
  await mongoose.disconnect();
}

seed().catch((e) => {
  console.error(e);
  process.exit(1);
});
