export type PageCommand = {
  currentPage: number;
  pageSize?: number;
};

export type PageResponse = {
  currentPage: number;
  pageSize: number;
  total: number;
  totalPage: number;
};
