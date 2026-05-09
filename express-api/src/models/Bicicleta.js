import mongoose from 'mongoose';

const bicicletaSchema = new mongoose.Schema({
  id: { type: Number, required: true, unique: true, index: true },
  modelo: { type: String, required: true },
  estado: {
    type: String,
    enum: ['DISPONIVEL', 'RESERVADA', 'EM_USO', 'EM_MANUTENCAO'],
    required: true,
  },
  estacaoAssociadaId: { type: Number, default: null },
  manutencoesId: { type: [Number], default: [] },
});

export const Bicicleta = mongoose.model('Bicicleta', bicicletaSchema);
