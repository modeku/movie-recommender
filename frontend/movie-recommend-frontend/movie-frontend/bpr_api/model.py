import torch
import torch.nn as nn

class BPR(nn.Module):
    def __init__(self, n_users, n_items, embedding_dim):
        super(BPR, self).__init__()
        self.user_embedding = nn.Embedding(n_users, embedding_dim)
        self.item_embedding = nn.Embedding(n_items, embedding_dim)
        nn.init.normal_(self.user_embedding.weight, std=0.01)
        nn.init.normal_(self.item_embedding.weight, std=0.01)

    def forward(self, user, pos_item, neg_item):
        u_emb = self.user_embedding(user)
        pos_emb = self.item_embedding(pos_item)
        neg_emb = self.item_embedding(neg_item)
        pos_score = torch.sum(u_emb * pos_emb, dim=1)
        neg_score = torch.sum(u_emb * neg_emb, dim=1)
        return pos_score, neg_score

    def predict(self, user, item):
        u_emb = self.user_embedding(user)
        i_emb = self.item_embedding(item)
        return torch.sum(u_emb * i_emb, dim=1)