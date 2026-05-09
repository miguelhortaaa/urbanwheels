import { Bicicleta } from '../models/Bicicleta.js';
import { Estacao } from '../models/Estacao.js';
import { AppError } from '../utils/errors.js';
import { getNextSequence } from '../utils/sequence.js';
import * as estacaoService from './estacaoService.js';

function mapToDto(b) {
  return {
    id: b.id,
    modelo: b.modelo,
    estado: b.estado,
    estacaoAssociadaId: b.estacaoAssociadaId,
    manutencoesId: b.manutencoesId?.length ? b.manutencoesId : [],
  };
}

export async function getAllBicicletas(estadoFilter) {
  const q = estadoFilter ? { estado: estadoFilter } : {};
  const list = await Bicicleta.find(q).sort({ id: 1 });
  return list.map(mapToDto);
}

export async function getBicicletaById(id) {
  const b = await Bicicleta.findOne({ id });
  if (!b) throw new AppError(`Bicicleta com id ${id} não encontrada.`, 404);
  return mapToDto(b);
}

async function findBicicletaOrThrow(id) {
  const b = await Bicicleta.findOne({ id });
  if (!b) throw new AppError(`Bicicleta com id ${id} não encontrada.`, 404);
  return b;
}

export async function createBicicleta(dto) {
  if (dto.estado === 'EM_USO' || dto.estado === 'EM_MANUTENCAO') {
    throw new AppError(
      `Não é possível criar uma bicicleta com estado ${dto.estado}. Deve iniciar como DISPONIVEL.`,
      400
    );
  }
  const b = new Bicicleta({
    id: await getNextSequence('bicicleta'),
    modelo: dto.modelo,
    estado: dto.estado || 'DISPONIVEL',
    manutencoesId: dto.manutencoesId || [],
  });

  if (dto.estacaoAssociadaId != null) {
    const estacao = await Estacao.findOne({ id: dto.estacaoAssociadaId });
    if (!estacao) {
      throw new AppError(`Estação com id ${dto.estacaoAssociadaId} não encontrada.`, 404);
    }
    const naEstacao = await estacaoService.countBicicletasNaEstacao(estacao.id);
    if (naEstacao >= estacao.capacidadeMaxima) {
      throw new AppError(
        `Não é possível adicionar bicicleta à estação ${estacao.nome}. Capacidade máxima atingida (${estacao.capacidadeMaxima}).`,
        400
      );
    }
    b.estacaoAssociadaId = estacao.id;
  }

  await b.save();
  return mapToDto(b);
}

export async function changeEstado(bicicletaId, novoEstado) {
  const b = await findBicicletaOrThrow(bicicletaId);
  if (b.estado === 'EM_USO' && novoEstado === 'EM_MANUTENCAO') {
    throw new AppError(
      `Não é possível colocar a bicicleta ${bicicletaId} em manutenção enquanto está EM_USO.`,
      400
    );
  }
  b.estado = novoEstado;
  await b.save();
  return mapToDto(b);
}

export async function moverBicicleta(bId, estacaoId) {
  const b = await findBicicletaOrThrow(bId);
  if (estacaoId == null) {
    b.estacaoAssociadaId = null;
    await b.save();
    return mapToDto(b);
  }
  const estacao = await Estacao.findOne({ id: estacaoId });
  if (!estacao) throw new AppError(`Estação com id ${estacaoId} não encontrada.`, 404);

  const naEstacao = await estacaoService.countBicicletasNaEstacao(estacao.id);
  if (naEstacao >= estacao.capacidadeMaxima) {
    throw new AppError(
      `Não é possível mover a bicicleta para a estação ${estacao.nome}. Capacidade máxima atingida.`,
      400
    );
  }
  b.estacaoAssociadaId = estacao.id;
  await b.save();
  return mapToDto(b);
}

export async function reservarBicicleta(bicicletaId) {
  const b = await findBicicletaOrThrow(bicicletaId);
  if (b.estado !== 'DISPONIVEL') {
    throw new AppError(
      `Não é possível reservar a bicicleta ${bicicletaId}. Estado atual: ${b.estado}`,
      400
    );
  }
  b.estado = 'RESERVADA';
  await b.save();
  return mapToDto(b);
}

export async function cancelarReserva(bicicletaId) {
  const b = await findBicicletaOrThrow(bicicletaId);
  if (b.estado !== 'RESERVADA') {
    throw new AppError(
      `Só é possível cancelar reserva se a bicicleta estiver RESERVADA. Estado atual: ${b.estado}`,
      400
    );
  }
  b.estado = 'DISPONIVEL';
  await b.save();
  return mapToDto(b);
}
