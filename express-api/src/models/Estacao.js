import mongoose from 'mongoose';

const estacaoSchema = new mongoose.Schema({
  id: { type: Number, required: true, unique: true, index: true },
  nome: { type: String, required: true, unique: true },
  latitude: { type: Number, required: true },
  longitude: { type: Number, required: true },
  capacidadeMaxima: { type: Number, required: true },
});

export const Estacao = mongoose.model('Estacao', estacaoSchema);
