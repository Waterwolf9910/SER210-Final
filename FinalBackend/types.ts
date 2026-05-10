// Shared types for the bank backend.
// These mirror the data classes in the Android app (FinalProject/.../data/*.kt)
// and the tables defined in index.ts.

export interface User {
  id: number;
  username: string;
  name: string;
  email: string;
  number: string;
  dob: number;
  friend_numbers: string[];
}

export interface Account {
  id: number;
  user_id: number;
  name: string;
  balance: number;
  acc_num: string;
  route_num: string;
  card_num: string;
}

export interface Transaction {
  id: number;
  account_id: number;
  vendor_name: string;
  amount: number;
  category: string | null;
  date: string;
}

export interface Budget {
  id: number;
  user_id: number;
  category: string;
  monthly_limit: number;
}

// --- Request bodies ---

export interface LoginRequest {
  email: string;
  password: string;
}

export interface SignupRequest {
  username: string;
  password: string;
  name: string;
  email: string;
  number: string,
  dob: number
}

export interface CreateAccountRequest {
  name: string;
  initial_balance?: number;
}

export interface TransferRequest {
  from_account_id: number;
  to_user_num?: string;
  to_account_id?: number;
  amount: number;
  // vendor_name?: string;
  // category?: string;
}

export interface CreateBudgetRequest {
  category: string;
  monthly_limit: number;
}

export interface UpdateBudgetRequest {
  category?: string;
  monthly_limit?: number;
}
