import { Estacao } from '../models/Estacao.js';
import { Bicicleta } from '../models/Bicicleta.js';
import { AppError } from '../utils/errors.js';
import { getNextSequence } from '../utils/sequence.js';

function mapToDto(e, bicicletasIds) {
  return {
    id: e.id,
    nome: e.nome,
    latitude: e.latitude,
    longitude: e.longitude,
    capacidadeMaxima: e.capacidadeMaxima,
    bicicletasIds,
  };
}

export async function getAllEstacoes() {
  const estacoes = await Estacao.find().sort({ id: 1 });
  const out = [];
  for (const e of estacoes) {
    const ids = await Bicicleta.find({ estacaoAssociadaId: e.id }).distinct('id');
    out.push(mapToDto(e, ids.sort((a, b) => a - b)));
  }
  return out;
}

export async function getEstacaoById(id) {
  const e = await Estacao.findOne({ id });
  if (!e) throw new AppError(`Estação com id ${id} não encontrada.`, 404);
  const ids = await Bicicleta.find({ estacaoAssociadaId: e.id }).distinct('id');
  return mapToDto(e, ids.sort((a, b) => a - b));
}

export async function createEstacao(dto) {
  if (!dto.nome || String(dto.nome).trim() === '') {
    throw new AppError('O nome da estação não pode ser vazio.', 400);
  }
  if (dto.capacidadeMaxima <= 0) {
    throw new AppError('A capacidade máxima deve ser maior que zero.', 400);
  }
  const exists = await Estacao.findOne({ nome: dto.nome.trim() });
  if (exists) {
    throw new AppError(`Já existe uma estação com o nome '${dto.nome}'.`, 400);
  }
  const lat = Math.round(dto.latitude * 1000000) / 1000000;
  const lon = Math.round(dto.longitude * 1000000) / 1000000;
  const id = await getNextSequence('estacao');
  const saved = await Estacao.create({
    id,
    nome: dto.nome.trim(),
    latitude: lat,
    longitude: lon,
    capacidadeMaxima: dto.capacidadeMaxima,
  });
  return mapToDto(saved, []);
}

export async function countBicicletasNaEstacao(estacaoId) {
  return Bicicleta.countDocuments({ estacaoAssociadaId: estacaoId });
}
