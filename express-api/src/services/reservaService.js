import { Reserva } from '../models/Reserva.js';
import { Cliente } from '../models/Cliente.js';
import { Bicicleta } from '../models/Bicicleta.js';
import { Estacao } from '../models/Estacao.js';
import { AppError } from '../utils/errors.js';
import { getNextSequence } from '../utils/sequence.js';

function mapToDto(r) {
  return {
    id: r.id,
    clienteId: r.clienteId,
    bicicletaId: r.bicicletaId,
    dataReserva: r.dataReserva,
  };
}

export async function reservarBicicleta(clienteId, bicicletaId, estacaoId) {
  const cliente = await Cliente.findOne({ id: clienteId });
  if (!cliente) throw new AppError(`Utilizador com id ${clienteId} não encontrado.`, 404);

  const reservaDoCliente = await Reserva.findOne({ clienteId });
  if (reservaDoCliente) {
    throw new AppError(
      `O cliente ${clienteId} já tem uma reserva ativa da bicicleta ${reservaDoCliente.bicicletaId}`,
      400
    );
  }

  const bicicleta = await Bicicleta.findOne({ id: bicicletaId });
  if (!bicicleta) throw new AppError(`Bicicleta com id ${bicicletaId} não encontrada.`, 404);

  if (bicicleta.estado !== 'DISPONIVEL') {
    throw new AppError(
      `A bicicleta ${bicicletaId} não está disponível. Estado atual: ${bicicleta.estado}`,
      400
    );
  }

  const reservaOutro = await Reserva.findOne({ bicicletaId });
  if (reservaOutro) {
    throw new AppError(`A bicicleta ${bicicletaId} já está reservada por outro cliente.`, 400);
  }

  const estacao = await Estacao.findOne({ id: estacaoId });
  if (!estacao) throw new AppError(`Estação com id ${estacaoId} não encontrada.`, 404);

  if (
    bicicleta.estacaoAssociadaId == null ||
    bicicleta.estacaoAssociadaId !== estacaoId
  ) {
    throw new AppError(`A bicicleta ${bicicletaId} não está na estação ${estacaoId}`, 400);
  }

  const reserva = await Reserva.create({
    id: await getNextSequence('reserva'),
    clienteId,
    bicicletaId,
    dataReserva: new Date(),
  });

  bicicleta.estado = 'RESERVADA';
  await bicicleta.save();

  return mapToDto(reserva);
}

export async function cancelarReserva(clienteId) {
  const cliente = await Cliente.findOne({ id: clienteId });
  if (!cliente) throw new AppError(`Utilizador com id ${clienteId} não encontrado.`, 404);

  const reserva = await Reserva.findOne({ clienteId });
  if (!reserva) {
    throw new AppError(`O cliente ${clienteId} não tem nenhuma reserva ativa.`, 400);
  }

  const bicicleta = await Bicicleta.findOne({ id: reserva.bicicletaId });
  if (!bicicleta) throw new AppError(`Bicicleta com id ${reserva.bicicletaId} não encontrada.`, 404);

  bicicleta.estado = 'DISPONIVEL';
  await bicicleta.save();
  await Reserva.deleteOne({ id: reserva.id });
}

export async function podeLevantarBicicleta(clienteId, bicicletaId) {
  const bicicleta = await Bicicleta.findOne({ id: bicicletaId });
  if (!bicicleta) throw new AppError(`Bicicleta com id ${bicicletaId} não encontrada.`, 404);
  if (bicicleta.estado !== 'RESERVADA') return false;
  const reserva = await Reserva.findOne({ bicicletaId });
  return reserva != null && reserva.clienteId === clienteId;
}

export async function clienteTemReservaAtiva(clienteId) {
  const cliente = await Cliente.findOne({ id: clienteId });
  if (!cliente) throw new AppError(`Utilizador com id ${clienteId} não encontrado.`, 404);
  const r = await Reserva.findOne({ clienteId });
  return r != null;
}

export async function getBicicletaReservadaPorCliente(clienteId) {
  const cliente = await Cliente.findOne({ id: clienteId });
  if (!cliente) throw new AppError(`Utilizador com id ${clienteId} não encontrado.`, 404);
  const r = await Reserva.findOne({ clienteId });
  return r ? r.bicicletaId : null;
}

export async function removerReservaAoLevantar(bicicletaId) {
  await Reserva.deleteMany({ bicicletaId });
}

export async function getReservaAtiva(clienteId) {
  const cliente = await Cliente.findOne({ id: clienteId });
  if (!cliente) throw new AppError(`Utilizador com id ${clienteId} não encontrado.`, 404);
  const r = await Reserva.findOne({ clienteId });
  return r ? mapToDto(r) : null;
}
